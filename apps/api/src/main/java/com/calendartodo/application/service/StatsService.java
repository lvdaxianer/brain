package com.calendartodo.application.service;

import com.calendartodo.domain.entity.Task;
import com.calendartodo.domain.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 统计服务类
 * 提供统计数据和看板数据
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final TaskRepository taskRepository;

    /**
     * 获取统计看板数据
     *
     * @param userId 用户ID
     * @return 统计数据
     */
    public Map<String, Object> getDashboard(UUID userId) {
        List<Task> allTasks = taskRepository.findByUserIdAndDeletedAtIsNull(userId);
        List<Task> completedTasks = taskRepository.findByUserIdAndIsCompletedAndDeletedAtIsNull(userId, true);
        List<Task> unfinishedTasks = taskRepository.findByUserIdAndIsCompletedAndDeletedAtIsNull(userId, false);

        // 计算完成率
        double completionRate = 0.0;
        if (!allTasks.isEmpty()) {
            completionRate = (double) completedTasks.size() / allTasks.size() * 100;
        }

        // 按日期统计任务分布
        Map<String, Long> tasksByDate = new HashMap<>();
        for (Task task : allTasks) {
            if (task.getDate() != null) {
                String dateKey = task.getDate().toString();
                tasksByDate.merge(dateKey, 1L, Long::sum);
            }
        }

        // 按周期类型统计
        Map<String, Long> tasksByCycleType = new HashMap<>();
        for (Task task : allTasks) {
            String cycleType = task.getCycleType() != null ? task.getCycleType().name() : "NONE";
            tasksByCycleType.merge(cycleType, 1L, Long::sum);
        }

        // 今日任务统计
        LocalDate today = LocalDate.now();
        List<Task> todayTasks = taskRepository.findByUserIdAndDateAndDeletedAtIsNull(userId, today);
        long todayCompletedCount = todayTasks.stream().filter(Task::isCompleted).count();

        // 本周任务统计
        LocalDate weekStart = today.minusDays(today.getDayOfWeek().getValue() - 1);
        LocalDate weekEnd = weekStart.plusDays(6);
        List<Task> weekTasks = taskRepository.findByUserIdAndDateBetweenAndDeletedAtIsNull(userId, weekStart, weekEnd);
        long weekCompletedCount = weekTasks.stream().filter(Task::isCompleted).count();

        // 构建返回结果
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalTasks", allTasks.size());
        dashboard.put("completedTasks", completedTasks.size());
        dashboard.put("unfinishedTasks", unfinishedTasks.size());
        dashboard.put("completionRate", Math.round(completionRate * 100.0) / 100.0);
        dashboard.put("tasksByDate", tasksByDate);
        dashboard.put("tasksByCycleType", tasksByCycleType);
        dashboard.put("todayTasks", todayTasks.size());
        dashboard.put("todayCompletedCount", todayCompletedCount);
        dashboard.put("weekTasks", weekTasks.size());
        dashboard.put("weekCompletedCount", weekCompletedCount);

        return dashboard;
    }

    /**
     * 获取任务完成率
     *
     * @param userId 用户ID
     * @return 完成率
     */
    public double getCompletionRate(UUID userId) {
        List<Task> allTasks = taskRepository.findByUserIdAndDeletedAtIsNull(userId);
        if (allTasks.isEmpty()) {
            return 0.0;
        }

        long completedCount = allTasks.stream()
                .filter(Task::isCompleted)
                .count();

        return Math.round((double) completedCount / allTasks.size() * 10000.0) / 100.0;
    }

    /**
     * 获取任务分布统计
     *
     * @param userId 用户ID
     * @return 任务分布
     */
    public Map<String, Long> getTaskDistribution(UUID userId) {
        List<Task> allTasks = taskRepository.findByUserIdAndDeletedAtIsNull(userId);

        Map<String, Long> distribution = new HashMap<>();
        distribution.put("total", (long) allTasks.size());
        distribution.put("completed", allTasks.stream().filter(Task::isCompleted).count());
        distribution.put("pending", allTasks.stream().filter(task -> !task.isCompleted()).count());

        // 按日期分组
        allTasks.stream()
                .filter(task -> task.getDate() != null)
                .forEach(task -> {
                    String dateKey = task.getDate().toString();
                    distribution.merge("date_" + dateKey, 1L, Long::sum);
                });

        return distribution;
    }
}