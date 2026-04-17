package com.calendartodo.domain.event;

import com.calendartodo.domain.entity.Task;

import java.time.LocalDate;
import java.util.UUID;

/**
 * 任务完成事件
 * 当任务被标记为已完成时发布
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class TaskCompletedEvent extends DomainEvent {

    private final UUID taskId;
    private final UUID userId;
    private final String title;
    private final LocalDate date;

    public TaskCompletedEvent(Task task) {
        super();
        this.taskId = task.getId();
        this.userId = task.getUserId();
        this.title = task.getTitle();
        this.date = task.getDate();
    }

    public UUID getTaskId() {
        return taskId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getDate() {
        return date;
    }
}