package com.backend.Entities.Domain;

import com.backend.Enums.CompanyStatus;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigInteger;
import java.time.Instant;

@Getter
@Setter
public class Company extends User {
    private int id;
    private String companyName;
    private String taxCode;
    private String description;
    private String logoUrl;
    private String website;
    private String address;
    private String scale;
    private CompanyStatus companyStatus;


    public Company(String email, String password, UserRole role, UserStatus status, String companyName) {
        super(email, password, role, status);
        this.companyName = companyName;
        this.companyStatus = CompanyStatus.pending;
    }

    public Company() {
    }

    @Override
    public User getUser() {
        return super.getUser();
    }
}
