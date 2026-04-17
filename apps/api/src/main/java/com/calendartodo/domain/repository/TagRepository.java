package com.calendartodo.domain.repository;

import com.calendartodo.domain.entity.Tag;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Tag 仓储接口
 * 定义在 Domain 层，由 Infrastructure 层实现
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public interface TagRepository {

    /**
     * 根据ID查找标签
     *
     * @param id 标签ID
     * @return Optional containing the tag if found
     */
    Optional<Tag> findById(UUID id);

    /**
     * 根据ID列表查找标签
     *
     * @param ids 标签ID列表
     * @param userId 用户ID
     * @return 标签列表
     */
    List<Tag> findByIdInAndUserId(List<UUID> ids, UUID userId);

    /**
     * 根据用户ID查找所有未删除的标签
     *
     * @param userId 用户ID
     * @return 标签列表
     */
    List<Tag> findByUserIdAndDeletedAtIsNull(UUID userId);

    /**
     * 保存标签
     *
     * @param tag 标签
     * @return 保存后的标签
     */
    Tag save(Tag tag);

    /**
     * 更新标签
     *
     * @param tag 标签
     * @return 更新后的标签
     */
    Tag update(Tag tag);

    /**
     * 根据ID删除标签（硬删除）
     *
     * @param id 标签ID
     */
    void deleteById(UUID id);
}