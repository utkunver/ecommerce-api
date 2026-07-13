package com.utku.ecommerceapi.catalog.category;

import com.utku.ecommerceapi.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Getter
@Entity
@SuperBuilder
@Table(name = "categories")
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Category extends BaseEntity {

    @Column(unique = true, nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private boolean active;

    public void updateName(String name) {
        this.name = name;
    }

    public void active(boolean active) {
        this.active = active;
    }

    public void deactivate() {
        this.active = false;
    }
}
