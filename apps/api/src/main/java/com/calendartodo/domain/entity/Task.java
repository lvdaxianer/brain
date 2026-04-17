package com.calendartodo.domain.entity;

import com.calendartodo.domain.vo.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Task 聚合根实体
 * 领域模型，不依赖任何基础设施框架
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class Task {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_DESCRIPTION_LENGTH = 2000;

    private final UUID id;
    private UUID userId;
    private String title;
    private String description;
    private LocalDate date;
    private LocalTime time;
    private CycleType cycleType;
    private String cycleValue;
    private Integer remindDays;
    private Boolean isCompleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
    private final List<Tag> tags;

    private Task() {
        this.id = null;
        this.tags = new ArrayList<>();
    }

    private Task(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.title = builder.title;
        this.description = builder.description;
        this.date = builder.date;
        this.time = builder.time;
        this.cycleType = builder.cycleType;
        this.cycleValue = builder.cycleValue;
        this.remindDays = builder.remindDays;
        this.isCompleted = builder.isCompleted;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.deletedAt = builder.deletedAt;
        this.tags = builder.tags != null ? new ArrayList<>(builder.tags) : new ArrayList<>();
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public CycleType getCycleType() {
        return cycleType;
    }

    public String getCycleValue() {
        return cycleValue;
    }

    public Integer getRemindDays() {
        return remindDays;
    }

    public Boolean getIsCompleted() {
        return isCompleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public List<Tag> getTags() {
        return new ArrayList<>(tags);
    }

    // Setters with validation
    public void setUserId(UUID userId) {
        this.userId = Objects.requireNonNull(userId, "userId must not be null");
    }

    public void setTitle(String title) {
        validateTitle(title);
        this.title = title;
    }

    public void setDescription(String description) {
        validateDescription(description);
        this.description = description;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public void setCycleType(CycleType cycleType) {
        this.cycleType = cycleType;
    }

    public void setCycleValue(String cycleValue) {
        this.cycleValue = cycleValue;
    }

    public void setRemindDays(Integer remindDays) {
        this.remindDays = remindDays;
    }

    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setDeletedAt(LocalDateTime deletedAt) {
        this.deletedAt = deletedAt;
    }

    // Domain methods
    public void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("Title cannot exceed " + MAX_TITLE_LENGTH + " characters");
        }
    }

    public void validateDescription(String description) {
        if (description != null && description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("Description cannot exceed " + MAX_DESCRIPTION_LENGTH + " characters");
        }
    }

    public void addTag(Tag tag) {
        if (tag != null && !this.tags.contains(tag)) {
            this.tags.add(tag);
        }
    }

    public void clearTags() {
        this.tags.clear();
    }

    public void complete() {
        this.isCompleted = true;
        this.updatedAt = LocalDateTime.now();
    }

    public void uncomplete() {
        this.isCompleted = false;
        this.updatedAt = LocalDateTime.now();
    }

    public void markDeleted() {
        this.deletedAt = LocalDateTime.now();
    }

    public void restore() {
        this.deletedAt = null;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isCompleted() {
        return Boolean.TRUE.equals(isCompleted);
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public TaskStatus getStatus() {
        if (isDeleted()) {
            return TaskStatus.DELETED;
        }
        return isCompleted() ? TaskStatus.COMPLETED : TaskStatus.PENDING;
    }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private UUID userId;
        private String title;
        private String description;
        private LocalDate date;
        private LocalTime time;
        private CycleType cycleType = CycleType.NONE;
        private String cycleValue;
        private Integer remindDays;
        private Boolean isCompleted = false;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;
        private List<Tag> tags;

        public Builder id(UUID id) {
            this.id = id;
            return this;
        }

        public Builder userId(UUID userId) {
            this.userId = userId;
            return this;
        }

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder date(LocalDate date) {
            this.date = date;
            return this;
        }

        public Builder time(LocalTime time) {
            this.time = time;
            return this;
        }

        public Builder cycleType(CycleType cycleType) {
            this.cycleType = cycleType;
            return this;
        }

        public Builder cycleValue(String cycleValue) {
            this.cycleValue = cycleValue;
            return this;
        }

        public Builder remindDays(Integer remindDays) {
            this.remindDays = remindDays;
            return this;
        }

        public Builder isCompleted(Boolean isCompleted) {
            this.isCompleted = isCompleted;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder deletedAt(LocalDateTime deletedAt) {
            this.deletedAt = deletedAt;
            return this;
        }

        public Builder tags(List<Tag> tags) {
            this.tags = tags;
            return this;
        }

        public Task build() {
            return new Task(this);
        }
    }

    public enum CycleType {
        NONE, DAILY, WEEKLY, MONTHLY, YEARLY, CRON
    }
}