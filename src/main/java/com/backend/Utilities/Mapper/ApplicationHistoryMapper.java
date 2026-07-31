package com.backend.Utilities.Mapper;

import com.backend.Entities.Domain.Application;
import com.backend.Entities.Domain.ApplicationHistory;
import com.backend.Entities.Domain.User;
import com.backend.Entities.JPA.ApplicationJPA;
import com.backend.Entities.JPA.ApplicationStatusHistoryJPA;
import com.backend.Exceptions.BusinessException;
import com.backend.Repositories.JPA.ApplicationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApplicationHistoryMapper {
    private final ApplicationJpaRepository applicationJpaRepository;
    private final UserMapper userMapper;

    public ApplicationHistory toDomain(ApplicationStatusHistoryJPA jpa){
        ApplicationHistory domain = new ApplicationHistory();
        domain.setId(jpa.getId());
        domain.setApplicationId(jpa.getApplication().getId());
        domain.setToStatus(jpa.getToStatus());
        domain.setFromStatus(jpa.getFromStatus());
        domain.setNote(jpa.getNote());
        domain.setChangedByUserId(jpa.getChangedByUser().getUserId());
        domain.setChangedAt(jpa.getChangedAt());

        return domain;
    }

    public ApplicationStatusHistoryJPA toJpa(ApplicationHistory domain, User user) throws BusinessException {
        ApplicationStatusHistoryJPA jpa = new ApplicationStatusHistoryJPA();
        jpa.setId(domain.getId());
        ApplicationJPA appJpa = applicationJpaRepository.findById(domain.getApplicationId()).orElseThrow(() -> new BusinessException("đơn ứng tuyển này không tồn tại"));
        jpa.setApplication(appJpa);
        jpa.setToStatus(jpa.getToStatus());
        jpa.setFromStatus(jpa.getFromStatus());
        jpa.setNote(jpa.getNote());
        if (user!=null) jpa.setChangedByUser(userMapper.toJPA(user));
        jpa.setChangedAt(jpa.getChangedAt());

        return jpa;
    }
}
