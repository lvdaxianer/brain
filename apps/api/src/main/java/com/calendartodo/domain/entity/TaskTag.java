package com.calendartodo.domain.entity;

import java.util.Objects;
import java.util.UUID;

/**
 * TaskTag 关联实体
 * 表示任务和标签之间的多对多关系
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class TaskTag {

    private final UUID taskId;
    private final UUID tagId;

    public TaskTag(UUID taskId, UUID tagId) {
        this.taskId = Objects.requireNonNull(taskId, "taskId must not be null");
        this.tagId = Objects.requireNonNull(tagId, "tagId must not be null");
    }

    // Getters
    public UUID getTaskId() {
        return taskId;
    }

    public UUID getTagId() {
        return tagId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TaskTag taskTag = (TaskTag) o;
        return Objects.equals(taskId, taskTag.taskId) && Objects.equals(tagId, taskTag.tagId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskId, tagId);
    }

    @Override
    public String toString() {
        return "TaskTag{taskId=" + taskId + ", tagId=" + tagId + "}";
    }
}