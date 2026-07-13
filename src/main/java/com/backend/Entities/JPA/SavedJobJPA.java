package com.backend.Entities.JPA;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "saved_jobs", schema = "joblink_db", indexes = {
        @Index(name = "unique_save",
                columnList = "candidate_id, job_id",
                unique = true),
        @Index(name = "job_id",
                columnList = "job_id")}, uniqueConstraints = {@UniqueConstraint(name = "UK6e7b2qng7km656gwv8c4cv8kj",
        columnNames = {
                "candidate_id",
                "job_id"})})
public class SavedJobJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "candidate_id", nullable = false)
    private CandidateJPA candidate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "job_id", nullable = false)
    private JobJPA job;

    @ColumnDefault("current_timestamp()")
    @Column(name = "saved_at",insertable = false,updatable = false)
    private Instant savedAt;

    //Object khi tạo một record mới
    public SavedJobJPA(CandidateJPA candidate, JobJPA job) {
        this.candidate = candidate;
        this.job = job;
    }

    public SavedJobJPA() {
    }
}