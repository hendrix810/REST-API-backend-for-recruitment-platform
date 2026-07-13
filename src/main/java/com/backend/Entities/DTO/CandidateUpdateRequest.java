package com.backend.Entities.DTO;

import com.backend.Enums.CandidateGender;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class CandidateUpdateRequest{
    private String full_name;
    private String phone;
    private String address;
    private LocalDate birth_date;
    private CandidateGender gender;
    private String skills;
    private String experience;
    private String education;

    private boolean isFullnameProvided = false;
    private boolean isPhoneProvided = false;
    private boolean isAddressProvided = false;
    private boolean isBirthDateProvided = false;
    private boolean isGenderProvided = false;
    private boolean isSkillsProvided = false;
    private boolean isExperienceProvided = false;
    private boolean isEducationProvided = false;

    public void setFull_name(String full_name) {
        if (full_name!=null&&!full_name.isBlank()) this.full_name = full_name;
        this.isFullnameProvided = true;
    }

    public void setPhone(String phone) {
        if (phone!=null&&!phone.isBlank()) this.phone = phone;
        this.isPhoneProvided = true;
    }

    public void setAddress(String address) {
        if (address!=null&&!address.isBlank())this.address = address;
        this.isAddressProvided = true;
    }

    public void setBirth_date(LocalDate birth_date) {
        if(birth_date!=null) this.birth_date = birth_date;
        this.isBirthDateProvided = true;
    }

    public void setGender(CandidateGender gender) {
        if (gender!=null) this.gender = gender;
        this.isGenderProvided = true;
    }

    public void setSkills(String skills) {
        if (skills!=null&&!skills.isBlank()) this.skills = skills;
        this.isSkillsProvided = true;
    }

    public void setExperience(String experience) {
        if (experience!=null&&!experience.isBlank()) this.experience = experience;
        this.isExperienceProvided = true;
    }

    public void setEducation(String education) {
        if (education!=null&&!education.isBlank()) this.education = education;
        this.isEducationProvided = true;
    }
}
