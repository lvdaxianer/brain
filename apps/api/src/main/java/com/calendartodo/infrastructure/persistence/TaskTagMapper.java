package com.calendartodo.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendartodo.infrastructure.persistence.entity.TaskTagEntity;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * TaskTag Mapper 接口
 * 继承 MyBatis Plus BaseMapper
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Mapper
public interface TaskTagMapper extends BaseMapper<TaskTagEntity> {

    @Insert("<script>" +
            "INSERT INTO task_tags (task_id, tag_id) VALUES " +
            "<foreach collection='tagIds' item='tagId' separator=','>" +
            "(#{taskId}, #{tagId})" +
            "</foreach>" +
            "</script>")
    void insertBatch(@Param("taskId") java.util.UUID taskId, @Param("tagIds") List<java.util.UUID> tagIds);

    @Delete("DELETE FROM task_tags WHERE task_id = #{taskId}")
    void deleteByTaskId(@Param("taskId") java.util.UUID taskId);
}