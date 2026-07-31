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
import com.backend.Exceptions.CandidateService.AlreadySaved;
import com.backend.Exceptions.CandidateService.CandidateNotFound;
import com.backend.Exceptions.CandidateService.NotCandidate;
import com.backend.Exceptions.CandidateService.NotSavedAnyJob;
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
import java.util.stream.Collectors;
import java.util.stream.Stream;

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
    public Candidate ReadCandidateByUserId(int userId) throws CandidateNotFound {
        CandidateJPA targetJpa = candidateJpaRepository.findByUser_UserId(userId).orElseThrow(CandidateNotFound::new);
        return candidateMapper.toDomain(targetJpa);
    }

    @Transactional
    public Candidate ReadCandidate(int id) throws CandidateNotFound {
        UserJPA userJpa = userJpaRepository.findById(id).orElseThrow(CandidateNotFound::new);
        CandidateJPA candidateJpa = candidateJpaRepository.findById(id).orElseThrow(CandidateNotFound::new);
        userJpa.setPassword(null);
        return candidateMapper.toDomain(candidateJpa);
    }

    @Transactional
    public Candidate UpdateCandidate(CandidateUpdateRequest request,User user) throws CandidateNotFound, BusinessException {
        Candidate targetCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(CandidateNotFound::new));

        if (request.isFullnameProvided()) targetCandidate.setFullname(request.getFull_name());
        if (request.isPhoneProvided()) targetCandidate.setPhone(request.getPhone());
        if (request.isAddressProvided()) targetCandidate.setAddress(request.getAddress());
        if (request.isBirthDateProvided()) targetCandidate.setBirthDate(request.getBirth_date());
        if (request.isGenderProvided()) targetCandidate.setGender(request.getGender());
        if (request.isSkillsProvided()) targetCandidate.setSkills(request.getSkills());
        if (request.isExperienceProvided()) targetCandidate.setExperience(request.getExperience());
        if (request.isEducationProvided()) targetCandidate.setEducation(request.getEducation());

        return candidateMapper.toDomain(candidateJpaRepository.saveAndFlush(candidateMapper.toJPA(targetCandidate)));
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

    public String uploadCandidateAvatar(User user, MultipartFile file) throws NotCandidate, BusinessException, IOException {
        if (user.getRole()!=UserRole.candidate) throw new NotCandidate();
        if (file==null) throw new BusinessException("không có ảnh để upload", 400);
        Candidate requestCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(NotCandidate::new));
        requestCandidate.setAvatarUrl(bucketService.uploadAvatar(file,requestCandidate));
        candidateJpaRepository.saveAndFlush(candidateMapper.toJPA(requestCandidate));
        return bucketService.getDomain()+requestCandidate.getAvatarUrl();
    }

    @Transactional(readOnly = true)
    public ArrayList<CandidateApplicationGetResponse> getCandidateApplications(int userId) throws CandidateNotFound {
        String domain = bucketService.getDomain();
        Candidate requestCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(userId).orElseThrow(CandidateNotFound::new));
        ArrayList<CandidateApplicationGetResponse> result = new ArrayList<>();

        for (ApplicationJPA applicationJPA:applicationJpaRepository.findByCandidateId(requestCandidate.getId())){
            Application application = applicationMapper.toDomain(applicationJPA);
            Job job = jobMapper.toDomain(applicationJPA.getJob());
            Company company = companyMapper.toDomain(applicationJPA.getJob().getCompany());
            String presignedCvUrl = bucketService.generatePresignedUrl(applicationJPA.getCvUrl());
            result.add(new CandidateApplicationGetResponse(application,job,company,domain,presignedCvUrl));
        }

        return result;
    }

    @Transactional(readOnly = true)
    public ArrayList<CandidateGetSavedJobResponse> getSavedJob(int userId) throws CandidateNotFound {
        String domain = bucketService.getDomain();
        Candidate currUser = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(userId).orElseThrow(CandidateNotFound::new));
        ArrayList<SavedJobJPA> savedJobjpaList =  savedJobJpaRepository.getDetailedByCandidate_Id(currUser.getId());
        return savedJobjpaList.stream().map(savedJobJPA -> new
                CandidateGetSavedJobResponse(
                        savedJobJPA.getId(),
                        savedJobJPA.getSavedAt(),
                jobMapper.toDomain(savedJobJPA.getJob()),
                companyMapper.toDomain(savedJobJPA.getJob().getCompany()),
                domain)
        ).collect(Collectors.toCollection(ArrayList::new));
    }

    @Transactional(readOnly = true)
    public void saveJob(int jobId, User user) throws NotCandidate, CandidateNotFound, AlreadySaved, BusinessException {
        JobJPA searchJobJpa = jobJPARepository.findById(jobId).orElseThrow(() -> new BusinessException("không có công việc bạn muốn lưu trong máy chủ", 404));
        CandidateJPA requestCandidateJpa = candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(CandidateNotFound::new);
        if (user.getRole() != UserRole.candidate) throw new NotCandidate();
        if(savedJobJpaRepository.existsByCandidateIdAndJobId(requestCandidateJpa.getId(), searchJobJpa.getId())) throw new AlreadySaved();
        savedJobJpaRepository.save(new SavedJobJPA(requestCandidateJpa,searchJobJpa));
    }

    @Transactional
    public void unSavejob(int jobId,User user) throws NotCandidate, NotSavedAnyJob, BusinessException {
        CandidateJPA requestCandidateJPA = null;
        if (user.getRole() != UserRole.candidate) throw new NotCandidate();
        else requestCandidateJPA = candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(CandidateNotFound::new);

        if (savedJobJpaRepository.count()==0) throw new NotSavedAnyJob();

        long deleteCount = savedJobJpaRepository.deleteByCandidateIdAndJobId(requestCandidateJPA.getId(),jobId);
        if (deleteCount == 0) throw new BusinessException("bạn chưa từng lưu job này", 400);
    }

    @Transactional
    public String uploadCv(User user, MultipartFile newCv) throws NotCandidate, IOException {
        Candidate requestCandidate = candidateMapper.toDomain(candidateJpaRepository.findByUser_UserId(user.getUserId()).orElseThrow(NotCandidate::new));
        String objectKey = bucketService.uploadCv(newCv,requestCandidate);
        requestCandidate.setCvUrl(objectKey);
        candidateJpaRepository.save(candidateMapper.toJPA(requestCandidate));
        return bucketService.getDomain()+objectKey;
    }
}