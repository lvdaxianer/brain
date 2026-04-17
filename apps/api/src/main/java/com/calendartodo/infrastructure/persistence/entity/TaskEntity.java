package com.calendartodo.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Task 数据库实体
 * 使用 MyBatis Plus 注解，不属于 Domain 层
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@TableName("tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TaskEntity {

    @TableId(type = IdType.ASSIGN_UUID)
    private UUID id;

    @TableField("user_id")
    private UUID userId;

    @TableField("title")
    private String title;

    @TableField("description")
    private String description;

    @TableField("date")
    private LocalDate date;

    @TableField("time")
    private LocalTime time;

    @TableField("cycle_type")
    private String cycleType;

    @TableField("cycle_value")
    private String cycleValue;

    @TableField("remind_days")
    private Integer remindDays;

    @TableField("is_completed")
    private Boolean isCompleted;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;

    @TableField("deleted_at")
    private LocalDateTime deletedAt;

    @TableField(exist = false)
    @Builder.Default
    private List<TagEntity> tags = new ArrayList<>();
}