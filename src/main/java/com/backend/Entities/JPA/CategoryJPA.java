package com.backend.Entities.JPA;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "categories", schema = "joblink_db", indexes = {
        @Index(name = "name",
                columnList = "name",
                unique = true),
        @Index(name = "slug",
                columnList = "slug",
                unique = true)}, uniqueConstraints = {
        @UniqueConstraint(name = "UKt8o6pivur7nn124jehx7cygw5",
                columnNames = {"name"}),
        @UniqueConstraint(name = "UKoul14ho7bctbefv8jywp5v3i2",
                columnNames = {"slug"})})
public class CategoryJPA {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Integer id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "slug", nullable = false, length = 100)
    private String slug;

    public CategoryJPA(Integer id, String name, String slug) {
        this.id = id;
        this.name = name;
        this.slug = slug;
    }

    public CategoryJPA() {
    }
}