package com.calendartodo.application.usecase;

import com.calendartodo.domain.entity.Tag;
import com.calendartodo.domain.repository.TagRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Tag 用例类
 * 负责处理 Tag 相关的业务逻辑，依赖 Domain 层的 Repository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Component
@RequiredArgsConstructor
public class TagUseCase {

    private final TagRepository tagRepository;

    /**
     * 创建标签
     *
     * @param userId 用户ID
     * @param name   标签名称
     * @param color  标签颜色
     * @return 创建的标签
     */
    @Transactional
    public Tag createTag(UUID userId, String name, String color) {
        Tag tag = Tag.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .name(name)
                .color(color)
                .createdAt(LocalDateTime.now())
                .build();

        // 验证标签
        tag.validateName(name);
        tag.validateColor(color);

        return tagRepository.save(tag);
    }

    /**
     * 获取标签详情
     *
     * @param tagId 标签ID
     * @param userId 用户ID
     * @return 标签
     */
    public Tag getTagById(UUID tagId, UUID userId) {
        Tag tag = tagRepository.findById(tagId)
                .orElseThrow(() -> new RuntimeException("Tag not found"));

        if (!tag.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to tag");
        }

        return tag;
    }

    /**
     * 获取用户所有标签
     *
     * @param userId 用户ID
     * @return 标签列表
     */
    public List<Tag> getTagsByUserId(UUID userId) {
        return tagRepository.findByUserIdAndDeletedAtIsNull(userId);
    }

    /**
     * 更新标签
     *
     * @param tagId  标签ID
     * @param userId 用户ID
     * @param name   新名称
     * @param color  新颜色
     * @return 更新后的标签
     */
    @Transactional
    public Tag updateTag(UUID tagId, UUID userId, String name, String color) {
        Tag tag = getTagById(tagId, userId);

        if (name != null) {
            tag.setName(name);
        }
        if (color != null) {
            tag.setColor(color);
        }

        return tagRepository.update(tag);
    }

    /**
     * 删除标签（软删除）
     *
     * @param tagId 标签ID
     * @param userId 用户ID
     */
    @Transactional
    public void deleteTag(UUID tagId, UUID userId) {
        Tag tag = getTagById(tagId, userId);
        tag.markDeleted();
        tagRepository.update(tag);
    }

    /**
     * 根据ID列表获取标签
     *
     * @param tagIds 标签ID列表
     * @param userId 用户ID
     * @return 标签列表
     */
    public List<Tag> getTagsByIds(List<UUID> tagIds, UUID userId) {
        return tagRepository.findByIdInAndUserId(tagIds, userId);
    }
}