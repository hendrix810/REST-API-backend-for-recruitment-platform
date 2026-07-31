package com.backend.Services;

import com.backend.Entities.Domain.*;
import com.backend.Entities.JPA.*;
import com.backend.Enums.UserRole;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.*;
import com.backend.Utilities.Mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {
    private final CandidateJpaRepository candidateJpaRepository;
    private final CompanyJpaRepository companyJpaRepository;
    private final JobJpaRepository jobJpaRepository;
    private final ApplicationJpaRepository applicationJPARepository;
    private final CandidateMapper candidateMapper;
    private final CompanyMapper companyMapper;
    private final JobMapper jobMapper;

    @Value("${ai.service.url:http://localhost:5000}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    private record MapEntry(String key, Object value) {}

    private Map<String, Object> ok(Map<String, Object> body) {
        return body;
    }

    private String getCvText(Candidate candidate) {
        StringBuilder sb = new StringBuilder();
        if (candidate.getCvUrl() != null && !candidate.getCvUrl().isBlank()) {
            sb.append("CV URL: ").append(candidate.getCvUrl()).append("\n");
        }
        if (candidate.getSkills() != null) sb.append("Skills: ").append(candidate.getSkills()).append("\n");
        if (candidate.getExperience() != null) sb.append("Experience: ").append(candidate.getExperience()).append("\n");
        if (candidate.getEducation() != null) sb.append("Education: ").append(candidate.getEducation()).append("\n");
        return sb.toString().trim();
    }

    private Candidate getCandidateByUser(User user) throws BusinessException {
        CandidateJPA candidateJpa = candidateJpaRepository.findByUser_UserId(user.getUserId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy hồ sơ ứng viên.", 404));
        return candidateMapper.toDomain(candidateJpa);
    }

    private boolean isAiAvailable() {
        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(aiServiceUrl + "/health", Map.class);
            return resp.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            return false;
        }
    }

    private Map<String, Object> aiUnavailableResponse() {
        Map<String, Object> resp = new HashMap<>();
        resp.put("message", "Dịch vụ AI chưa sẵn sàng hoặc cấu hình kết nối chưa đúng.");
        resp.put("ai_offline", true);
        return resp;
    }

    public Map<String, Object> health() {
        Map<String, Object> result = new HashMap<>();
        try {
            ResponseEntity<Map> resp = restTemplate.getForEntity(aiServiceUrl + "/health", Map.class);
            result.put("online", true);
            if (resp.getBody() != null) result.putAll(resp.getBody());
        } catch (Exception e) {
            result.put("online", false);
            result.put("message", "Dịch vụ AI chưa sẵn sàng hoặc cấu hình kết nối chưa đúng.");
        }
        return result;
    }

    public Object chat(String message, List<Map<String, String>> history) throws BusinessException {
        if (message == null || message.isBlank()) throw new BusinessException("Vui lòng nhập tin nhắn.", 400);
        if (!isAiAvailable()) return aiUnavailableResponse();

        Map<String, Object> body = new HashMap<>();
        body.put("message", message);
        if (history != null && !history.isEmpty()) {
            List<Map<String, String>> trimmed = history.stream().limit(8).map(h -> {
                Map<String, String> m = new HashMap<>();
                m.put("role", h.getOrDefault("role", "user"));
                String content = h.getOrDefault("content", "");
                m.put("content", content.length() > 800 ? content.substring(0, 800) : content);
                return m;
            }).toList();
            body.put("history", trimmed);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Object> resp = restTemplate.postForEntity(aiServiceUrl + "/chat", entity, Object.class);
            return resp.getBody();
        } catch (Exception e) {
            log.error("AI service chat error: {}", e.getMessage());
            return aiUnavailableResponse();
        }
    }

    public Map<String, Object> matchJob(User user, int jobId) throws BusinessException {
        Candidate candidate = getCandidateByUser(user);
        String cvText = getCvText(candidate);
        if (cvText.length() < 20) {
            throw new BusinessException("Vui lòng tải CV PDF/DOCX hoặc cập nhật kỹ năng, kinh nghiệm để có kết quả chính xác hơn.", 400);
        }

        JobJPA jobJpa = jobJpaRepository.findById(jobId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy tin tuyển dụng.", 404));
        if (!isAiAvailable()) return aiUnavailableResponse();

        Map<String, Object> body = new HashMap<>();
        body.put("cv_text", cvText);
        body.put("job_title", jobJpa.getTitle());
        body.put("job_description", jobJpa.getDescription());
        body.put("job_requirements", jobJpa.getRequirements());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> resp = restTemplate.postForEntity(aiServiceUrl + "/match", entity, Map.class);
            Map<String, Object> result = resp.getBody() != null ? new HashMap<>(resp.getBody()) : new HashMap<>();
            result.put("input_source", candidate.getCvUrl() != null ? "cv" : "profile");
            result.put("cv_read_warning", null);
            return result;
        } catch (Exception e) {
            log.error("AI service match error: {}", e.getMessage());
            return aiUnavailableResponse();
        }
    }

    public Map<String, Object> recommend(User user) throws BusinessException {
        Candidate candidate = getCandidateByUser(user);
        String cvText = getCvText(candidate);
        if (cvText.length() < 20) {
            throw new BusinessException("Vui lòng tải CV PDF/DOCX hoặc cập nhật kỹ năng, kinh nghiệm để có kết quả chính xác hơn.", 400);
        }

        List<JobJPA> activeJobs = jobJpaRepository.findAll().stream()
                .filter(j -> j.getStatus() == com.backend.Enums.JobStatus.active)
                .sorted(Comparator.comparing(JobJPA::getCreatedAt).reversed())
                .limit(30)
                .toList();

        if (!isAiAvailable()) return aiUnavailableResponse();

        List<Map<String, Object>> jobList = activeJobs.stream().map(j -> {
            Map<String, Object> m = new HashMap<>();
            m.put("job_id", j.getId());
            m.put("title", j.getTitle());
            m.put("description", j.getDescription());
            m.put("requirements", j.getRequirements());
            m.put("salary_min", j.getSalaryMin());
            m.put("salary_max", j.getSalaryMax());
            m.put("location", j.getLocation());
            return m;
        }).toList();

        Map<String, Object> body = new HashMap<>();
        body.put("cv_text", cvText);
        body.put("jobs", jobList);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> resp = restTemplate.postForEntity(aiServiceUrl + "/recommend", entity, Map.class);
            Map<String, Object> aiResult = resp.getBody() != null ? resp.getBody() : new HashMap<>();
            Map<String, Object> result = new HashMap<>(aiResult);
            result.put("input_source", candidate.getCvUrl() != null ? "cv" : "profile");
            result.put("cv_read_warning", null);
            return result;
        } catch (Exception e) {
            log.error("AI service recommend error: {}", e.getMessage());
            return aiUnavailableResponse();
        }
    }

    public Map<String, Object> analyzeCv(User user) throws BusinessException {
        Candidate candidate = getCandidateByUser(user);
        String cvText = getCvText(candidate);
        if (cvText.length() < 30) {
            throw new BusinessException("Hồ sơ quá ít thông tin. Vui lòng tải CV hoặc cập nhật đầy đủ kỹ năng, kinh nghiệm, học vấn.", 400);
        }

        if (!isAiAvailable()) return aiUnavailableResponse();

        Map<String, Object> body = new HashMap<>();
        body.put("cv_text", cvText);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> resp = restTemplate.postForEntity(aiServiceUrl + "/analyze-cv", entity, Map.class);
            Map<String, Object> result = resp.getBody() != null ? new HashMap<>(resp.getBody()) : new HashMap<>();
            result.put("input_source", candidate.getCvUrl() != null ? "cv" : "profile");
            result.put("cv_read_warning", null);
            return result;
        } catch (Exception e) {
            log.error("AI service analyze-cv error: {}", e.getMessage());
            return aiUnavailableResponse();
        }
    }

    public Map<String, Object> analyzeCvByCandidateId(User user, int candidateId) throws BusinessException {
        if (user.getRole() != UserRole.admin) {
            throw new BusinessException("Bạn không có quyền truy cập chức năng này.", 403);
        }

        CandidateJPA candidateJpa = candidateJpaRepository.findById(candidateId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy ứng viên.", 404));
        Candidate candidate = candidateMapper.toDomain(candidateJpa);
        String cvText = getCvText(candidate);
        if (cvText.length() < 30) {
            throw new BusinessException("Hồ sơ của ứng viên quá ít thông tin để phân tích.", 400);
        }

        if (!isAiAvailable()) return aiUnavailableResponse();

        Map<String, Object> body = new HashMap<>();
        body.put("cv_text", cvText);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> resp = restTemplate.postForEntity(aiServiceUrl + "/analyze-cv", entity, Map.class);
            Map<String, Object> result = resp.getBody() != null ? new HashMap<>(resp.getBody()) : new HashMap<>();
            result.put("candidate_name", candidate.getFullname());
            result.put("input_source", candidate.getCvUrl() != null ? "cv" : "profile");
            result.put("cv_read_warning", null);
            return result;
        } catch (Exception e) {
            log.error("AI service analyze-cv error: {}", e.getMessage());
            return aiUnavailableResponse();
        }
    }

    public Map<String, Object> analyzeApplication(User user, int applicationId) throws BusinessException {
        ApplicationJPA applicationJpa = applicationJPARepository.findById(applicationId)
                .orElseThrow(() -> new BusinessException("Không tìm thấy đơn ứng tuyển.", 404));

        if (user.getRole() == UserRole.company) {
            CompanyJPA companyJpa = companyJpaRepository.findByUser_UserId(user.getUserId())
                    .orElseThrow(() -> new BusinessException("Không tìm thấy hồ sơ công ty.", 404));
            JobJPA jobJpa = jobJpaRepository.findById(applicationJpa.getJob().getId()).orElse(null);
            if (jobJpa == null || jobJpa.getCompany().getId() != companyJpa.getId()) {
                throw new BusinessException("Bạn không có quyền phân tích đơn ứng tuyển này.", 403);
            }
        } else if (user.getRole() != UserRole.admin) {
            throw new BusinessException("Bạn không có quyền truy cập chức năng này.", 403);
        }

        CandidateJPA candidateJpa = candidateJpaRepository.findById(applicationJpa.getCandidate().getId())
                .orElseThrow(() -> new BusinessException("Không tìm thấy ứng viên.", 404));
        Candidate candidate = candidateMapper.toDomain(candidateJpa);
        String cvText = getCvText(candidate);
        if (cvText.length() < 30) {
            throw new BusinessException("Hồ sơ của ứng viên quá ít thông tin để phân tích.", 400);
        }

        if (!isAiAvailable()) return aiUnavailableResponse();

        Map<String, Object> body = new HashMap<>();
        body.put("cv_text", cvText);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<Map> resp = restTemplate.postForEntity(aiServiceUrl + "/analyze-cv", entity, Map.class);
            Map<String, Object> result = resp.getBody() != null ? new HashMap<>(resp.getBody()) : new HashMap<>();
            result.put("candidate_name", candidate.getFullname());
            result.put("input_source", candidate.getCvUrl() != null ? "cv" : "profile");
            result.put("cv_read_warning", null);

            if (result.containsKey("score") && result.containsKey("label")) {
                applicationJpa.setAiScore(new java.math.BigDecimal(result.get("score").toString()));
                applicationJpa.setAiLabel((String) result.get("label"));
                applicationJpa.setAiAnalyzedAt(Instant.now());
                applicationJPARepository.save(applicationJpa);
            }

            return result;
        } catch (Exception e) {
            log.error("AI service analyze-application error: {}", e.getMessage());
            return aiUnavailableResponse();
        }
    }
}
