package com.calendartodo.domain.vo;

/**
 * Task 状态值对象
 * 不可变对象，表示任务的当前状态
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public enum TaskStatus {

    /**
     * 待处理状态
     */
    PENDING,

    /**
     * 已完成状态
     */
    COMPLETED,

    /**
     * 已删除状态（软删除）
     */
    DELETED
}