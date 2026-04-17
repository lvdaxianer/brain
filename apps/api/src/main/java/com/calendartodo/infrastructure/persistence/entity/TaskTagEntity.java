package com.calendartodo.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.util.UUID;

/**
 * TaskTag 数据库实体
 * 使用 MyBatis Plus 注解，不属于 Domain 层
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@TableName("task_tags")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskTagEntity {

    @TableField("task_id")
    private UUID taskId;

    @TableField("tag_id")
    private UUID tagId;
}