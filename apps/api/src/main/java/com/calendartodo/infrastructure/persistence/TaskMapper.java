package com.calendartodo.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendartodo.infrastructure.persistence.entity.TaskEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Task Mapper 接口
 * 继承 MyBatis Plus BaseMapper，操作 TaskEntity
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Mapper
public interface TaskMapper extends BaseMapper<TaskEntity> {

    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND deleted_at IS NULL ORDER BY date ASC")
    List<TaskEntity> findByUserIdAndDeletedAtIsNull(@Param("userId") UUID userId);

    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND deleted_at IS NOT NULL ORDER BY created_at DESC")
    List<TaskEntity> findByUserIdAndDeletedAtIsNotNull(@Param("userId") UUID userId);

    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND is_completed = #{isCompleted} AND deleted_at IS NULL ORDER BY date ASC")
    List<TaskEntity> findByUserIdAndIsCompletedAndDeletedAtIsNull(@Param("userId") UUID userId, @Param("isCompleted") Boolean isCompleted);

    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND date BETWEEN #{startDate} AND #{endDate} AND deleted_at IS NULL ORDER BY date ASC")
    List<TaskEntity> findByUserIdAndDateBetweenAndDeletedAtIsNull(@Param("userId") UUID userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND date = #{date} AND deleted_at IS NULL")
    List<TaskEntity> findByUserIdAndDateAndDeletedAtIsNull(@Param("userId") UUID userId, @Param("date") LocalDate date);

    @Select("SELECT * FROM tasks WHERE user_id = #{userId} AND deleted_at IS NULL AND (LOWER(title) LIKE LOWER(CONCAT('%', #{keyword}, '%')) OR LOWER(description) LIKE LOWER(CONCAT('%', #{keyword}, '%')))")
    List<TaskEntity> searchByKeyword(@Param("userId") UUID userId, @Param("keyword") String keyword);
}