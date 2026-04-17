package com.calendartodo.domain.factory;

import com.calendartodo.domain.entity.Task;
import com.calendartodo.domain.entity.Tag;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * Task 工厂类
 * 封装 Task 聚合根的创建逻辑，确保创建出有效的任务对象
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public final class TaskFactory {

    private TaskFactory() {
        // 私有构造函数，防止实例化
    }

    /**
     * 创建新任务
     *
     * @param userId      用户ID
     * @param title       标题
     * @param description 描述
     * @param date        日期
     * @param time        时间
     * @param cycleType   周期类型
     * @param cycleValue  周期值
     * @param remindDays  提前提醒天数
     * @param tags        标签列表
     * @return 新创建的任务
     */
    public static Task createTask(
            UUID userId,
            String title,
            String description,
            LocalDate date,
            LocalTime time,
            Task.CycleType cycleType,
            String cycleValue,
            Integer remindDays,
            List<Tag> tags) {

        LocalDateTime now = LocalDateTime.now();

        Task task = Task.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .title(title)
                .description(description)
                .date(date)
                .time(time)
                .cycleType(cycleType != null ? cycleType : Task.CycleType.NONE)
                .cycleValue(cycleValue)
                .remindDays(remindDays)
                .isCompleted(false)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // 验证标题
        task.validateTitle(title);

        // 添加标签
        if (tags != null) {
            tags.forEach(task::addTag);
        }

        return task;
    }

    /**
     * 从现有数据重建任务（用于从数据库加载）
     *
     * @param id          ID
     * @param userId      用户ID
     * @param title       标题
     * @param description 描述
     * @param date        日期
     * @param time        时间
     * @param cycleType   周期类型
     * @param cycleValue  周期值
     * @param remindDays  提前提醒天数
     * @param isCompleted 是否已完成
     * @param createdAt   创建时间
     * @param updatedAt   更新时间
     * @param deletedAt   删除时间
     * @param tags        标签列表
     * @return 任务实例
     */
    public static Task rebuildTask(
            UUID id,
            UUID userId,
            String title,
            String description,
            LocalDate date,
            LocalTime time,
            Task.CycleType cycleType,
            String cycleValue,
            Integer remindDays,
            Boolean isCompleted,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime deletedAt,
            List<Tag> tags) {

        return Task.builder()
                .id(id)
                .userId(userId)
                .title(title)
                .description(description)
                .date(date)
                .time(time)
                .cycleType(cycleType)
                .cycleValue(cycleValue)
                .remindDays(remindDays)
                .isCompleted(isCompleted)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .deletedAt(deletedAt)
                .tags(tags)
                .build();
    }
}