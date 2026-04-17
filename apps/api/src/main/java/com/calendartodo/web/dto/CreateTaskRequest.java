package com.calendartodo.web.dto;

import com.calendartodo.domain.entity.Task;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

/**
 * 创建任务请求 DTO
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Getter
@Setter
public class CreateTaskRequest {

    private String title;
    private String description;
    private LocalDate date;
    private LocalTime time;
    private Task.CycleType cycleType;
    private String cycleValue;
    private Integer remindDays;
    private List<UUID> tagIds;
}