package com.calendartodo.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendartodo.infrastructure.persistence.entity.TagEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.UUID;

/**
 * Tag Mapper 接口
 * 继承 MyBatis Plus BaseMapper，操作 TagEntity
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Mapper
public interface TagMapper extends BaseMapper<TagEntity> {

    @Select("SELECT * FROM tags WHERE user_id = #{userId} AND deleted_at IS NULL ORDER BY name ASC")
    List<TagEntity> findByUserIdAndDeletedAtIsNull(@Param("userId") UUID userId);

    @Select("<script>SELECT * FROM tags WHERE id IN <foreach collection='ids' item='id' open='(' separator=',' close=')'>#{id}</foreach> AND user_id = #{userId} AND deleted_at IS NULL</script>")
    List<TagEntity> findByIdInAndUserId(@Param("ids") List<UUID> ids, @Param("userId") UUID userId);
}