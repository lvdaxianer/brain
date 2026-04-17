package com.calendartodo.domain.event;

import java.util.ArrayList;
import java.util.List;

/**
 * 领域事件发布者接口
 * 用于发布领域事件，支持同步和异步发布
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public interface DomainEventPublisher {

    /**
     * 发布单个领域事件
     *
     * @param event 领域事件
     */
    void publish(DomainEvent event);

    /**
     * 发布多个领域事件
     *
     * @param events 领域事件列表
     */
    default void publishAll(List<DomainEvent> events) {
        events.forEach(this::publish);
    }
}