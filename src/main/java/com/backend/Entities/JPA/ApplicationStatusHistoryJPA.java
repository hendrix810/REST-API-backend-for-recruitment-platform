package com.backend.Entities.JPA;

import com.backend.Enums.ApplicationStatus;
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
@Table(name = "application_status_history", schema = "joblink_db", indexes = {
        @Index(name = "application_id",
                columnList = "application_id"),
        @Index(name = "changed_by_user_id",
                columnList = "changed_by_user_id")})
public class ApplicationStatusHistoryJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn(name = "application_id", nullable = false)
    private ApplicationJPA application;

    @Column(name = "from_status", length = 20)
    @Enumerated(EnumType.STRING)
    private ApplicationStatus fromStatus;

    @Column(name = "to_status", nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private ApplicationStatus toStatus;

    @Lob
    @Column(name = "note")
    private String note;

    @ManyToOne(fetch = FetchType.EAGER)
    @OnDelete(action = OnDeleteAction.SET_NULL)
    @JoinColumn(name = "changed_by_user_id")
    private UserJPA changedByUser;

    @ColumnDefault("current_timestamp()")
    @Column(name = "changed_at")
    private Instant changedAt;


}