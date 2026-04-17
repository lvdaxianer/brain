package com.calendartodo.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 创建标签请求 DTO
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTagRequest {

    private String name;

    private String color;
}