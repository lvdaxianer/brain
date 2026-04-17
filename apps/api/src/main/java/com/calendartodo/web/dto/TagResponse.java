package com.calendartodo.web.dto;

import com.calendartodo.domain.entity.Tag;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 标签响应 DTO
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TagResponse {

    private UUID id;
    private UUID userId;
    private String name;
    private String color;
    private LocalDateTime createdAt;

    public static TagResponse fromDomain(Tag tag) {
        return TagResponse.builder()
                .id(tag.getId())
                .userId(tag.getUserId())
                .name(tag.getName())
                .color(tag.getColor())
                .createdAt(tag.getCreatedAt())
                .build();
    }
}