package com.calendartodo.domain.repository;

import com.calendartodo.domain.entity.Note;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Note 仓储接口
 * 定义在 Domain 层，由 Infrastructure 层实现
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public interface NoteRepository {

    /**
     * 根据ID查找便签
     *
     * @param id 便签ID
     * @return Optional containing the note if found
     */
    Optional<Note> findById(UUID id);

    /**
     * 根据用户ID查找所有便签
     *
     * @param userId 用户ID
     * @return 便签列表
     */
    List<Note> findByUserId(UUID userId);

    /**
     * 根据用户ID和日期查找便签
     *
     * @param userId 用户ID
     * @param date 日期
     * @return 便签列表
     */
    List<Note> findByUserIdAndDate(UUID userId, LocalDate date);

    /**
     * 根据关键字搜索便签
     *
     * @param userId 用户ID
     * @param keyword 关键字
     * @return 匹配的便签列表
     */
    List<Note> searchByKeyword(UUID userId, String keyword);

    /**
     * 保存便签
     *
     * @param note 便签
     * @return 保存后的便签
     */
    Note save(Note note);

    /**
     * 更新便签
     *
     * @param note 便签
     * @return 更新后的便签
     */
    Note update(Note note);

    /**
     * 根据ID删除便签（硬删除）
     *
     * @param id 便签ID
     */
    void deleteById(UUID id);
}