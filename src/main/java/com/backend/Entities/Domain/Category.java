package com.backend.Entities.Domain;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Category {
    public Integer id;
    public String name;
    public String slug;

    public Category(String name, String slug) {
        this.name = name;
        this.slug = slug;
    }

    public Category(Integer id, String name, String slug) {
        this.id = id;
        this.name = name;
        this.slug = slug;
    }
}
