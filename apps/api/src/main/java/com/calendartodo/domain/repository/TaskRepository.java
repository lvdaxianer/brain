package com.calendartodo.domain.repository;

import com.calendartodo.domain.entity.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Task 仓储接口
 * 定义在 Domain 层，由 Infrastructure 层实现
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public interface TaskRepository {

    /**
     * 根据ID查找任务
     *
     * @param id 任务ID
     * @return Optional containing the task if found
     */
    Optional<Task> findById(UUID id);

    /**
     * 根据用户ID查找所有未删除的任务
     *
     * @param userId 用户ID
     * @return 任务列表
     */
    List<Task> findByUserIdAndDeletedAtIsNull(UUID userId);

    /**
     * 根据用户ID查找已删除的任务（回收站）
     *
     * @param userId 用户ID
     * @return 已删除的任务列表
     */
    List<Task> findByUserIdAndDeletedAtIsNotNull(UUID userId);

    /**
     * 根据用户ID和完成状态查找未删除的任务
     *
     * @param userId 用户ID
     * @param isCompleted 是否已完成
     * @return 任务列表
     */
    List<Task> findByUserIdAndIsCompletedAndDeletedAtIsNull(UUID userId, Boolean isCompleted);

    /**
     * 根据用户ID和日期范围查找未删除的任务
     *
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 任务列表
     */
    List<Task> findByUserIdAndDateBetweenAndDeletedAtIsNull(UUID userId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据用户ID和日期查找未删除的任务
     *
     * @param userId 用户ID
     * @param date 日期
     * @return 任务列表
     */
    List<Task> findByUserIdAndDateAndDeletedAtIsNull(UUID userId, LocalDate date);

    /**
     * 根据关键字搜索任务
     *
     * @param userId 用户ID
     * @param keyword 关键字
     * @return 匹配的任务列表
     */
    List<Task> searchByKeyword(UUID userId, String keyword);

    /**
     * 保存任务
     *
     * @param task 任务
     * @return 保存后的任务
     */
    Task save(Task task);

    /**
     * 更新任务
     *
     * @param task 任务
     * @return 更新后的任务
     */
    Task update(Task task);

    /**
     * 根据ID删除任务（硬删除）
     *
     * @param id 任务ID
     */
    void deleteById(UUID id);
}