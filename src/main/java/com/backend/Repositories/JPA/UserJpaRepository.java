package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.UserJPA;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserJpaRepository extends JpaRepository<UserJPA, Integer> {
    Optional<UserJPA> findByEmail(String email);
    boolean existsByEmail(String email);
}
