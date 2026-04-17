package com.calendartodo.domain.entity;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Tag 实体
 * 领域模型，不依赖任何基础设施框架
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class Tag {

    private static final int MAX_NAME_LENGTH = 50;
    private static final String COLOR_PATTERN = "^#[0-9A-Fa-f]{6}$";

    private final UUID id;
    private UUID userId;
    private String name;
    private String color;
    private LocalDateTime createdAt;
    private LocalDateTime deletedAt;

    private Tag() {
        this.id = null;
    }

    private Tag(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.name = builder.name;
        this.color = builder.color;
        this.createdAt = builder.createdAt;
        this.deletedAt = builder.deletedAt;
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getColor() {
        return color;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    // Setters
    public void setUserId(UUID userId) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
    }

    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    public void setColor(String color) {
        validateColor(color);
        this.color = color;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    // Domain methods
    public void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Tag name cannot be null or empty");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Tag name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
    }

    public void validateColor(String color) {
        if (color == null || !color.matches(COLOR_PATTERN)) {
            throw new IllegalArgumentException("Tag color must be a valid hex color code (e.g., #FF6B6B)");
        }
    }

    public void markDeleted() {
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.deletedAt = null;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID userId;
        private String name;
        private String color;
        private LocalDateTime createdAt;
        private LocalDateTime deletedAt;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder color(String color) {
            this.color = color;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder deletedAt(LocalDateTime deletedAt) {
            this.deletedAt = deletedAt;
            return this;
        }

        public Tag build() {
            return new Tag(this);
        }
    }
}