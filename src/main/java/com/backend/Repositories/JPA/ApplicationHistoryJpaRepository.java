package com.backend.Repositories.JPA;

import com.backend.Entities.JPA.ApplicationStatusHistoryJPA;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationHistoryJpaRepository extends JpaRepository<ApplicationStatusHistoryJPA,Integer> {
}
