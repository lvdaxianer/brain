package com.calendartodo.infrastructure.persistence.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * User 数据库实体
 * 使用 MyBatis Plus 注解，不属于 Domain 层
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@TableName("users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {

    @TableId(type = IdType.INPUT)
    private String id;

    @TableField("email")
    private String email;

    @TableField("password")
    private String password;

    @TableField("avatar")
    private String avatar;

    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}