package com.calendartodo.domain.repository;

import com.calendartodo.domain.entity.User;

import java.util.Optional;
import java.util.UUID;

/**
 * User 仓储接口
 * 定义在 Domain 层，由 Infrastructure 层实现
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public interface UserRepository {

    /**
     * 根据ID查找用户
     *
     * @param id 用户ID
     * @return Optional containing the user if found
     */
    Optional<User> findById(UUID id);

    /**
     * 根据邮箱查找用户
     *
     * @param email 邮箱
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * 保存用户
     *
     * @param user 用户
     * @return 保存后的用户
     */
    User save(User user);

    /**
     * 更新用户
     *
     * @param user 用户
     * @return 更新后的用户
     */
    User update(User user);

    /**
     * 根据ID删除用户（硬删除）
     *
     * @param id 用户ID
     */
    void deleteById(UUID id);

    /**
     * 检查邮箱是否已存在
     *
     * @param email 邮箱
     * @return true if exists
     */
    boolean existsByEmail(String email);
}