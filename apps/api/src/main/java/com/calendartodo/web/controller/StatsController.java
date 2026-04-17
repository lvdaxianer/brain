package com.calendartodo.web.controller;

import com.calendartodo.application.service.StatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * 统计控制器
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@RestController
@RequestMapping("/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    /**
     * Get current authenticated user ID from SecurityContext
     */
    private UUID getCurrentUserId() {
        return (UUID) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 获取统计看板数据
     */
    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboard() {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(statsService.getDashboard(userId));
    }

    /**
     * 获取任务完成率
     */
    @GetMapping("/completion-rate")
    public ResponseEntity<Map<String, Double>> getCompletionRate() {
        UUID userId = getCurrentUserId();
        double rate = statsService.getCompletionRate(userId);
        return ResponseEntity.ok(Map.of("completionRate", rate));
    }

    /**
     * 获取任务分布
     */
    @GetMapping("/distribution")
    public ResponseEntity<Map<String, Long>> getDistribution() {
        UUID userId = getCurrentUserId();
        return ResponseEntity.ok(statsService.getTaskDistribution(userId));
    }
}
