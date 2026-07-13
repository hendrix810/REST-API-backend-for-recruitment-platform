package com.backend.Services;

import com.backend.Entities.DTO.CandidateApplicationGetResponse;
import com.backend.Entities.DTO.CandidateGetSavedJobResponse;
import com.backend.Entities.DTO.CandidateUpdateRequest;
import com.backend.Entities.Domain.*;
import com.backend.Entities.JPA.*;
import com.backend.Enums.CandidateGender;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.*;
import com.backend.Utilities.Mapper.*;
import com.nimbusds.jose.proc.SecurityContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CandidateService {
    private final UserJpaRepository userJpaRepository;
    private final UserService userService;
    private final JobMapper jobMapper;
    private final CompanyMapper companyMapper;
    private final JobJpaRepository jobJPARepository;
    private final CandidateJpaRepository candidateJpaRepository;
    private final BucketService bucketService;
    private final ApplicationJpaRepository applicationJpaRepository;
    private final SavedJobJpaRepository savedJobJpaRepository;
    private final ApplicationMapper applicationMapper;
    private final CandidateMapper candidateMapper;
    private final UserMapper userMapper;

    @Transactional
    public Candidate CreateCandidate(String email, String password, String fullName) throws Exception {
        Candidate newCandidate = new Candidate(email,password,UserRole.candidate,UserStatus.active,fullName);

        UserJPA newUserInfo = userJpaRepository.saveAndFlush(userMapper.toJPA(newCandidate.getUser()));

        CandidateJPA curr = candidateMapper.toJPA(newCandidate);
        curr.setUser(newUserInfo);

        CandidateJPA candidateInfo = candidateJpaRepository.saveAndFlush(curr);

        try {
            return candidateMapper.toDomain(candidateInfo);
        } catch (Exception e) {
            log.error("Không thể tạo candidate mới do {}",e.getMessage());
            throw new Exception();
        }
    }

    @Transactional
    public Candidate ReadCandidateByUserId(int userId) throws Exception {
        CandidateJPA targetJpa = candidateJpaRepository.findByUser_UserId(userId).orElse(null);
        if(targetJpa==null) throw new BusinessException("không có dữ liệu");
        return candidateMapper.toDomain(targetJpa);
    }

    @Transactional
    public Candidate ReadCandidate(int id) throws Exception {
        UserJPA userJpa = userJpaRepository.findById(id).orElse(null);
        CandidateJPA candidateJpa = candidateJpaRepository.findById(id).orElse(null);
        if (userJpa == null || candidateJpa == null) {
            log.error("không thể lấy thông tin user {} do không có record trong db",id);
            throw new BusinessException("tài khoản không tồn tại");
        }
        userJpa.setPassword(null);
        return candidateMapper.toDomain(candidateJpa);
    }

//    public List<Candidate> ReadAllCandidates() {
//        return candidateJpaRepository.findAll().stream()
//                .map(cj -> {
//                    UserJPA uj = userJpaRepository.findById(cj.getUserId()).orElse(null);
//                    assert uj != null;
//                    uj.setPassword(null);
//                    return candidateMapper.toDomain(uj, cj);
//                })
//                .collect(Collectors.toList());
//    }

    @Transactional
    public Candidate UpdateCandidate(CandidateUpdateRequest request,User user) throws Exception {
        try {
            Candidate targetCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()-> new BusinessException("người dùng không tồn tại")));

            if (request.isFullnameProvided()) targetCandidate.setFullname(request.getFull_name());
            if (request.isPhoneProvided()) targetCandidate.setPhone(request.getPhone());
            if (request.isAddressProvided()) targetCandidate.setAddress(request.getAddress());
            if (request.isBirthDateProvided()) targetCandidate.setBirthDate(request.getBirth_date());
            if (request.isGenderProvided()) targetCandidate.setGender(request.getGender());
            if (request.isSkillsProvided()) targetCandidate.setSkills(request.getSkills());
            if (request.isExperienceProvided()) targetCandidate.setExperience(request.getExperience());
            if (request.isEducationProvided()) targetCandidate.setEducation(request.getEducation());

            return candidateMapper.toDomain(candidateJpaRepository.saveAndFlush(candidateMapper.toJPA(targetCandidate)));
        } catch (Exception e) {
            log.error("không thể cập nhật ứng viên do {}",e.getMessage());
            throw new Exception();
        }
    }

    @Transactional
    public void DeleteCandidate(int id) {
        CandidateJPA candidateJpa = candidateJpaRepository.findById(id).orElse(null);
        if (candidateJpa != null) {
            int userId = candidateJpa.getUser().getUserId();
            candidateJpaRepository.deleteById(id);
            userJpaRepository.deleteById(userId);
        }
    }

    public String uploadCandidateAvatar(User user, MultipartFile file) throws Exception {
        if (user.getRole()!=UserRole.candidate) throw new BusinessException("bạn không có quyền");
        if (file==null) throw new BusinessException("không có ảnh để upload");
        Candidate requestCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()->new BusinessException("bạn không có quyền")));
        try {
            requestCandidate.setAvatarUrl(bucketService.uploadAvatar(file,requestCandidate));
            candidateJpaRepository.saveAndFlush(candidateMapper.toJPA(requestCandidate));
            return bucketService.getDomain()+requestCandidate.getAvatarUrl();
        } catch (Exception e) {
            log.error("Yêu cầu upload avatar không thành công do {}", e.getMessage());
            throw new Exception(e);
        }
    }

    @Transactional(readOnly = true)
    public ArrayList<CandidateApplicationGetResponse> getCandidateApplications(int userId) throws Exception {
        String domain = bucketService.getDomain();
        Candidate requestCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(userId).orElseThrow(()->new BusinessException("người dùng thực hiện việc này không tồn tại")));
        ArrayList<CandidateApplicationGetResponse> result = new ArrayList<>();

        for (ApplicationJPA applicationJPA:applicationJpaRepository.findByCandidateId(requestCandidate.getId())){
            Application application = applicationMapper.toDomain(applicationJPA);
            Job job = jobMapper.toDomain(applicationJPA.getJob());
            Company company = companyMapper.toDomain(applicationJPA.getJob().getCompany());
            result.add(new CandidateApplicationGetResponse(application,job,company,domain));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public ArrayList<CandidateGetSavedJobResponse> getSavedJob(int userId) throws Exception {
        Candidate currUser = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(userId).orElseThrow(()->new BusinessException("Người dùng không tồn tại trong hệ thống")));
        ArrayList<SavedJobJPA> savedJobjpaList =  savedJobJpaRepository.getDetailedByCandidate_Id(currUser.getId());
        return savedJobjpaList.stream().map(savedJobJPA -> new
                CandidateGetSavedJobResponse(
                        savedJobJPA.getId(),
                        savedJobJPA.getSavedAt(),
                jobMapper.toDomain(savedJobJPA.getJob()),
                companyMapper.toDomain(savedJobJPA.getJob().getCompany()))
        ).collect(Collectors.toCollection(ArrayList::new));
    }


    //Flow:
    // - Check xem người dùng có thông tin trong bảng ứng viên không
    // - Check xem có công việc với jobid không
    // - Check xem người có lưu công việc đó không
    // - Lưu công việc
    @Transactional(readOnly = true)
    public void saveJob(int jobId, User user) throws Exception {
        JobJPA searchJobJpa = jobJPARepository.findById(jobId).orElseThrow(() -> new BusinessException("không có công việc bạn muốn lưu trong máy chủ"));
        CandidateJPA requestCandidateJpa = candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()->new BusinessException("bạn không phải là người ứng tuyển"));
        if(savedJobJpaRepository.existsByCandidateIdAndJobId(requestCandidateJpa.getId(), searchJobJpa.getId()))throw new BusinessException("bạn đã từng lưu công việc này rồi");
        savedJobJpaRepository.save(new SavedJobJPA(requestCandidateJpa,searchJobJpa));
    }

    //FLow:
    // - Check xem người dùng có phải ứng viên hoặc có trường thông tin trong bảng ứng viên
    // - Check xem người dùng đã lưu bất kỳ job nào chưa
    // - Check xem người dùng đã từng lưu job với job id chưa

    @Transactional
    public void unSavejob(int jobId,User user) throws BusinessException {
        CandidateJPA requestCandidateJPA = null;
        if (user.getRole() != UserRole.candidate) throw new BusinessException("bạn không phải ứng viên để làm việc này");
        else requestCandidateJPA = candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(() -> new BusinessException("bạn không phải ứng viên hoặc không có thông tin của bạn để làm việc này"));

        if (savedJobJpaRepository.count()==0) throw new BusinessException("bạn chưa lưu công việc nào hết");

        long deleteCount = savedJobJpaRepository.deleteByCandidateIdAndJobId(requestCandidateJPA.getId(),jobId);
        if (deleteCount == 0) throw new BusinessException("bạn chưa từng lưu job này");
    }

    @Transactional
    public String uploadCv(User user, MultipartFile newCv) throws BusinessException, IOException {
        Candidate requestCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(()->new BusinessException("bạn không có quyền")));
        String objectKey = bucketService.uploadCv(newCv,requestCandidate);
        requestCandidate.setCvUrl(objectKey);
        candidateJpaRepository.save(candidateMapper.toJPA(requestCandidate));
        return bucketService.getDomain()+objectKey;
    }
}
