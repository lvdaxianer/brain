package com.calendartodo.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendartodo.infrastructure.persistence.entity.NoteEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Note Mapper 接口
 * 继承 MyBatis Plus BaseMapper，操作 NoteEntity
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Mapper
public interface NoteMapper extends BaseMapper<NoteEntity> {

    @Select("SELECT * FROM notes WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<NoteEntity> findByUserId(@Param("userId") UUID userId);

    @Select("SELECT * FROM notes WHERE user_id = #{userId} AND date = #{date} ORDER BY created_at DESC")
    List<NoteEntity> findByUserIdAndDate(@Param("userId") UUID userId, @Param("date") LocalDate date);

    @Select("SELECT * FROM notes WHERE user_id = #{userId} AND LOWER(content) LIKE LOWER(CONCAT('%', #{keyword}, '%')) ORDER BY created_at DESC")
    List<NoteEntity> searchByKeyword(@Param("userId") UUID userId, @Param("keyword") String keyword);
}