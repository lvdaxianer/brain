package com.calendartodo.domain.event;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * 简单的领域事件发布者实现
 * 使用内存队列进行事件发布
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
@Slf4j
@Component
public class SimpleDomainEventPublisher implements DomainEventPublisher {

    private final List<DomainEvent> eventQueue = new CopyOnWriteArrayList<>();

    @Override
    public void publish(DomainEvent event) {
        log.info("Publishing domain event: {} with ID: {}", event.getClass().getSimpleName(), event.getEventId());
        eventQueue.add(event);
    }

    /**
     * 获取所有已发布的事件（主要用于测试）
     *
     * @return 事件列表
     */
    public List<DomainEvent> getPublishedEvents() {
        return new ArrayList<>(eventQueue);
    }

    /**
     * 清空所有已发布的事件（主要用于测试）
     */
    public void clear() {
        eventQueue.clear();
    }
}