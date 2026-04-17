package com.calendartodo.web.controller;

import com.calendartodo.application.usecase.TagUseCase;
import com.calendartodo.domain.entity.Tag;
import com.calendartodo.web.dto.CreateTagRequest;
import com.calendartodo.web.dto.TagResponse;
import com.calendartodo.web.dto.UpdateTagRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Tag 控制器
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {

    private final TagUseCase tagUseCase;

    /**
     * Get current authenticated user ID from SecurityContext
     */
    private UUID getCurrentUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 获取标签列表
     */
    @GetMapping
    public ResponseEntity<List<TagResponse>> getTags() {
        UUID userId = getCurrentUserId();
        List<Tag> tags = tagUseCase.getTagsByUserId(userId);
        return ResponseEntity.ok(tags.stream()
                .map(TagResponse::fromDomain)
                .collect(Collectors.toList()));
    }

    /**
     * 获取标签详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<TagResponse> getTagById(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        Tag tag = tagUseCase.getTagById(id, userId);
        return ResponseEntity.ok(TagResponse.fromDomain(tag));
    }

    /**
     * 创建标签
     */
    @PostMapping
    public ResponseEntity<TagResponse> createTag(@RequestBody CreateTagRequest request) {
        UUID userId = getCurrentUserId();
        Tag tag = tagUseCase.createTag(userId, request.getName(), request.getColor());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(TagResponse.fromDomain(tag));
    }

    /**
     * 更新标签
     */
    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> updateTag(
            @PathVariable UUID id,
            @RequestBody UpdateTagRequest request) {
        UUID userId = getCurrentUserId();
        Tag tag = tagUseCase.updateTag(id, userId, request.getName(), request.getColor());
        return ResponseEntity.ok(TagResponse.fromDomain(tag));
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        tagUseCase.deleteTag(id, userId);
        return ResponseEntity.noContent().build();
    }
}
