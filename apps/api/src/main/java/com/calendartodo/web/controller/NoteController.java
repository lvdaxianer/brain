package com.calendartodo.web.controller;

import com.calendartodo.application.usecase.NoteUseCase;
import com.calendartodo.domain.entity.Note;
import com.calendartodo.web.dto.CreateNoteRequest;
import com.calendartodo.web.dto.NoteResponse;
import com.calendartodo.web.dto.UpdateNoteRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Note 控制器
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteUseCase noteUseCase;

    /**
     * Get current authenticated user ID from SecurityContext
     */
    private UUID getCurrentUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 获取便签列表
     */
    @GetMapping
    public ResponseEntity<List<NoteResponse>> getNotes(@RequestParam(required = false) LocalDate date) {
        UUID userId = getCurrentUserId();
        List<Note> notes;
        if (date != null) {
            notes = noteUseCase.getNotesByDate(userId, date);
        } else {
            notes = noteUseCase.getNotesByUserId(userId);
        }

        return ResponseEntity.ok(notes.stream()
                .map(NoteResponse::fromDomain)
                .collect(Collectors.toList()));
    }

    /**
     * 获取便签详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<NoteResponse> getNoteById(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        Note note = noteUseCase.getNoteById(id, userId);
        return ResponseEntity.ok(NoteResponse.fromDomain(note));
    }

    /**
     * 创建便签
     */
    @PostMapping
    public ResponseEntity<NoteResponse> createNote(@RequestBody CreateNoteRequest request) {
        UUID userId = getCurrentUserId();
        Note note = noteUseCase.createNote(userId, request.getContent(), request.getDate());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(NoteResponse.fromDomain(note));
    }

    /**
     * 更新便签
     */
    @PutMapping("/{id}")
    public ResponseEntity<NoteResponse> updateNote(
            @PathVariable UUID id,
            @RequestBody UpdateNoteRequest request) {
        UUID userId = getCurrentUserId();
        Note note = noteUseCase.updateNote(id, userId, request.getContent(), request.getDate());
        return ResponseEntity.ok(NoteResponse.fromDomain(note));
    }

    /**
     * 删除便签
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNote(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        noteUseCase.deleteNote(id, userId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 搜索便签
     */
    @GetMapping("/search")
    public ResponseEntity<List<NoteResponse>> searchNotes(@RequestParam(required = false) String q) {
        UUID userId = getCurrentUserId();
        List<Note> notes = noteUseCase.searchNotes(userId, q);
        return ResponseEntity.ok(notes.stream()
                .map(NoteResponse::fromDomain)
                .collect(Collectors.toList()));
    }
}
