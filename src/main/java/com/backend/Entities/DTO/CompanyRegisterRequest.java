package com.backend.Entities.DTO;

public record CompanyRegisterRequest(String email,String password,String company_name,String tax_code,String address,Boolean terms_accepted) {
}
