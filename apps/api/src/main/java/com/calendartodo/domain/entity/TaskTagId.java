package com.calendartodo.domain.entity;

import lombok.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * TaskTag 复合主键类
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Getter
@Setter
@EqualsAndHashCode
public class TaskTagId implements Serializable {

    private UUID taskId;
    private UUID tagId;

    public TaskTagId() {}

    public TaskTagId(UUID taskId, UUID tagId) {
        this.taskId = taskId;
        this.tagId = tagId;
    }
}