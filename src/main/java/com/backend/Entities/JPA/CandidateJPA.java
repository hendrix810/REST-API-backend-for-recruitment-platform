package com.backend.Entities.JPA;

import com.backend.Enums.CandidateGender;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "candidates", schema = "joblink_db", indexes = {@Index(name = "user_id",
        columnList = "user_id")})
public class CandidateJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "user_id", nullable = false)
    private UserJPA user;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "address")
    private String address;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Lob
    @Column(name = "gender")
    @Enumerated(EnumType.STRING)
    private CandidateGender gender;

    @Lob
    @Column(name = "skills")
    private String skills;

    @Lob
    @Column(name = "experience")
    private String experience;

    @Lob
    @Column(name = "education")
    private String education;

    @Column(name = "cv_url")
    private String cvUrl;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at")
    private Instant createdAt;

    @ColumnDefault("1")
    @Column(name = "is_searchable", nullable = false)
    private Boolean isSearchable;


}