package com.calendartodo.domain.vo;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 分页结果 VO
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Getter
@Setter
@Builder
public class PageResult<T> {

    private List<T> content;
    private Integer page;
    private Integer size;
    private Long total;
}
