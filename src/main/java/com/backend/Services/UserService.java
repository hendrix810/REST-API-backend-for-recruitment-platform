package com.backend.Services;

import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.UserJPA;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.UserJpaRepository;
import com.backend.Utilities.Mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserJpaRepository userJpaRepository;
    private final UserMapper userMapper;

    public User CreateUser(String email, String password, UserRole role, UserStatus status) throws Exception {
        User domain = new User();
        domain.setEmail(email);
        domain.setPassword(password);
        domain.setRole(role);
        domain.setStatus(status);

        try {
            UserJPA jpa = userMapper.toJPA(domain);
            jpa = userJpaRepository.save(jpa);
            return userMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("không thể tạo tài khoản người dùng do {}",e.getMessage());
            throw new Exception();
        }
    }

    public User ReadUser(int id) throws Exception {
        UserJPA jpa = userJpaRepository.findById(id).orElse(null);
        if (jpa == null) throw new BusinessException("không có dữ liệu");

        try {
            return userMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("không thể truy xuất dữ liệu người dùng do {}",e.getMessage());
            throw new Exception();
        }
    }

    public User ReadUserByEmail(String email) throws Exception {
        UserJPA jpa = userJpaRepository.findByEmail(email).orElse(null);
        try {
            return userMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("không thể truy xuất dữ liệu người dùng do {}",e.getMessage());
            throw new Exception();
        }
    }

    public List<User> ReadAllUsers() throws Exception {
        return userJpaRepository.findAll().stream()
                .map(userMapper::toDomain)
                .collect(Collectors.toList());
    }

    public User UpdateUser(int id, String email, UserStatus status) throws Exception {
        UserJPA jpa = userJpaRepository.findById(id).orElse(null);
        if (jpa == null) return null;

        User domain = new User();
        domain.setEmail(email);
        domain.setStatus(status);
        userMapper.merge(jpa, domain);
        jpa = userJpaRepository.save(jpa);
        try {
            return userMapper.toDomain(jpa);
        } catch (Exception e) {
            log.error("không thể cập nhật dữ liệu người dùng do {}",e.getMessage());
            throw new Exception();
        }
    }

    public void DeleteUser(int id) {
        userJpaRepository.deleteById(id);
    }

    public boolean ExistsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }
}
