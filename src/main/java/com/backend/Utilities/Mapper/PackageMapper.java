package com.backend.Utilities.Mapper;

import com.backend.Entities.JPA.PackageJPA;
import com.backend.Entities.Domain.Package;
import com.backend.Repositories.JPA.PackageJpaRepository;
import org.springframework.stereotype.Component;

@Component
public class PackageMapper {
    public Package toDomain(PackageJPA jpa){
        return new Package(
                jpa.getId(),
                jpa.getName(),
                jpa.getCode(),
                jpa.getPrice(),
                jpa.getDurationDays(),
                jpa.getMaxJobPosts(),
                jpa.getMaxVipPosts(),
                jpa.getCanSearchCv(),
                jpa.getMaxCvViews(),
                jpa.getDescription(),
                jpa.getIsActive(),
                jpa.getSortOrder(),
                jpa.getCreatedAt()
                );
    }

    public PackageJPA toJPA(Package pac){
        PackageJPA jpa = new PackageJPA();

        if(pac.getId()!=0)jpa.setId(pac.getId());
        jpa.setName(pac.getName());
        jpa.setCode(pac.getCode());
        jpa.setPrice(pac.getPrice());
        jpa.setDurationDays(pac.getDurationDays());
        jpa.setMaxJobPosts(pac.getMaxJobPosts());
        jpa.setMaxVipPosts(pac.getMaxVipPosts());
        jpa.setCanSearchCv(pac.isCanSearchCv());
        jpa.setMaxCvViews(pac.getMaxCvViews());
        jpa.setDescription(pac.getDescription());
        jpa.setIsActive(pac.isActive());
        jpa.setSortOrder(pac.getSortOrder());

        return jpa;
    }
}
