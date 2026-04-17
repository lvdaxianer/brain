package com.calendartodo.infrastructure.persistence;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.calendartodo.infrastructure.persistence.entity.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * User Mapper 接口
 * 继承 MyBatis Plus BaseMapper，操作 UserEntity
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Mapper
public interface UserMapper extends BaseMapper<UserEntity> {

    @Select("SELECT * FROM users WHERE id = #{id} LIMIT 1")
    UserEntity findById(@Param("id") String id);

    @Select("SELECT * FROM users WHERE email = #{email} LIMIT 1")
    UserEntity findByEmail(@Param("email") String email);

    @Select("SELECT COUNT(*) FROM users WHERE email = #{email}")
    int existsByEmail(@Param("email") String email);
}