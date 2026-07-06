package com.backend.Services;

import com.backend.Entities.Domain.Candidate;
import com.backend.Entities.JPA.CandidateJPA;
import com.backend.Entities.JPA.UserJPA;
import com.backend.Enums.CandidateGender;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.CandidateJpaRepository;
import com.backend.Repositories.JPA.UserJpaRepository;
import com.backend.Utilities.Mapper.CandidateMapper;
import com.backend.Utilities.Mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class CandidateService {
    private final UserJpaRepository userJpaRepository;
    private final UserService userService;
    private final CandidateJpaRepository candidateJpaRepository;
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

    public Candidate ReadCandidateByUserId(int userId) throws Exception {
        CandidateJPA targetJpa = candidateJpaRepository.findByUser_UserId(userId).orElse(null);
        if(targetJpa==null) throw new BusinessException("không có dữ liệu");
        return candidateMapper.toDomain(targetJpa);
    }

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
    public Candidate UpdateCandidate(int userId, String fullName, String phone, String address,
                                     LocalDate birthDate, CandidateGender gender,
                                     String skills, String experience, String education,
                                     String cvUrl, String avatarUrl) throws Exception {
        CandidateJPA candidateJpa = candidateJpaRepository.findByUser_UserId(userId).orElse(null);
        if (candidateJpa == null) return null;

        Candidate domain = new Candidate();
        domain.setFullname(fullName);
        domain.setPhone(phone);
        domain.setAddress(address);
        domain.setBirthDate(birthDate);
        domain.setGender(gender);
        domain.setSkills(skills);
        domain.setExperience(experience);
        domain.setEducation(education);
        domain.setCvUrl(cvUrl);
        domain.setAvatarUrl(avatarUrl);
        candidateMapper.mergeCandidateJPA(candidateJpa, domain);
        candidateJpa = candidateJpaRepository.save(candidateJpa);

        UserJPA userJpa = userJpaRepository.findById(userId).orElse(null);
        try {
            return candidateMapper.toDomain(candidateJpa);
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
}
