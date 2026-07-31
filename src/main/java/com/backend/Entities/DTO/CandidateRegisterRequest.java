package com.backend.Entities.DTO;

public record CandidateRegisterRequest (String email,String password,String full_name,Boolean terms_accepted) {
}
