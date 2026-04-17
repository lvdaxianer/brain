package com.calendartodo.application.usecase;

import com.calendartodo.domain.entity.Note;
import com.calendartodo.domain.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Note 用例类
 * 负责处理 Note 相关的业务逻辑，依赖 Domain 层的 Repository 接口
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Component
@RequiredArgsConstructor
public class NoteUseCase {

    private final NoteRepository noteRepository;

    /**
     * 创建便签
     *
     * @param userId  用户ID
     * @param content 内容
     * @param date    日期（可选）
     * @return 创建的便签
     */
    @Transactional
    public Note createNote(UUID userId, String content, LocalDate date) {
        Note note = Note.builder()
                .id(UUID.randomUUID())
                .userId(userId)
                .content(content)
                .date(date)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return noteRepository.save(note);
    }

    /**
     * 获取便签详情
     *
     * @param noteId 便签ID
     * @param userId 用户ID
     * @return 便签
     */
    public Note getNoteById(UUID noteId, UUID userId) {
        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        if (!note.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to note");
        }

        return note;
    }

    /**
     * 获取用户所有便签
     *
     * @param userId 用户ID
     * @return 便签列表
     */
    public List<Note> getNotesByUserId(UUID userId) {
        return noteRepository.findByUserId(userId);
    }

    /**
     * 获取用户指定日期的便签
     *
     * @param userId 用户ID
     * @param date   日期
     * @return 便签列表
     */
    public List<Note> getNotesByDate(UUID userId, LocalDate date) {
        return noteRepository.findByUserIdAndDate(userId, date);
    }

    /**
     * 更新便签
     *
     * @param noteId  便签ID
     * @param userId  用户ID
     * @param content 新内容
     * @param date    新日期（可选）
     * @return 更新后的便签
     */
    @Transactional
    public Note updateNote(UUID noteId, UUID userId, String content, LocalDate date) {
        Note note = getNoteById(noteId, userId);

        if (content != null) {
            note.updateContent(content);
        }
        if (date != null) {
            note.setDate(date);
        }

        return noteRepository.update(note);
    }

    /**
     * 删除便签
     *
     * @param noteId 便签ID
     * @param userId 用户ID
     */
    @Transactional
    public void deleteNote(UUID noteId, UUID userId) {
        Note note = getNoteById(noteId, userId);
        noteRepository.deleteById(noteId);
    }

    /**
     * 搜索便签
     *
     * @param userId  用户ID
     * @param keyword 关键字
     * @return 匹配的便签列表
     */
    public List<Note> searchNotes(UUID userId, String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getNotesByUserId(userId);
        }
        return noteRepository.searchByKeyword(userId, keyword);
    }
}