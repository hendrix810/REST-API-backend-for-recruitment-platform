package com.backend.Entities.JPA;

import com.backend.Enums.UserOauthProvider;
import com.backend.Enums.UserRole;
import com.backend.Enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "users", schema = "joblink_db", indexes = {@Index(name = "email",
        columnList = "email",
        unique = true)}, uniqueConstraints = {
        @UniqueConstraint(name = "UK6dotkott2kjsp8vw4d0m25fb7",
                columnNames = {"email"}),
        @UniqueConstraint(name = "uq_oauth",
                columnNames = {
                        "oauth_provider",
                        "oauth_id"})})
public class UserJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer userId;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "password")
    private String password;

    @Lob
    @Column(name = "role", nullable = false)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    @ColumnDefault("'active'")
    @Lob
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @Column(name = "oauth_provider", length = 20)
    @Enumerated(EnumType.STRING)
    private UserOauthProvider provider;

    @Column(name = "oauth_id", length = 100)
    private String oauthId;

    @Column(name = "display_name", length = 150)
    private String displayName;

    @Column(name = "social_avatar")
    private String socialAvatar;

    @ColumnDefault("current_timestamp()")
    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @ColumnDefault("current_timestamp()")
    @Column(name = "updated_at", insertable = false)
    private Instant updatedAt;

    @Column(name = "terms_accepted_at")
    private Instant termsAcceptedAt;

    @Column(name = "terms_version", length = 20)
    private String termsVersion;
}
