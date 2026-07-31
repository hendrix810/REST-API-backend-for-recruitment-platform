package com.backend.Entities.JPA;

import com.backend.Enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "applications", schema = "joblink_db", indexes = {@Index(name = "candidate_id",
        columnList = "candidate_id")}, uniqueConstraints = {@UniqueConstraint(name = "unique_application",
        columnNames = {
                "job_id",
                "candidate_id"})})
public class ApplicationJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "job_id", nullable = false)
    private JobJPA job;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateJPA candidate;

    @Column(name = "cv_url")
    private String cvUrl;

    @Lob
    @Column(name = "cover_letter")
    private String coverLetter;

    @ColumnDefault("'pending'")
    @Lob
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private ApplicationStatus status;

    @ColumnDefault("current_timestamp()")
    @Column(name = "applied_at",insertable = false,updatable = false)
    private Instant appliedAt;

    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at",insertable = false)
    private Instant updatedAt;

    // ApplicationJPA.java - thêm vào class
    @Column(name = "ai_score", precision = 5, scale = 2)
    private BigDecimal aiScore;

    @Column(name = "ai_label", length = 50)
    private String aiLabel;

    @Column(name = "ai_analyzed_at")
    private Instant aiAnalyzedAt;

    @Column(name = "status_note")
    @Lob
    private String statusNote;

    public ApplicationJPA(JobJPA job, CandidateJPA candidate) {
        this.job = job;
        this.candidate = candidate;
    }

    public ApplicationJPA() {
    }
}