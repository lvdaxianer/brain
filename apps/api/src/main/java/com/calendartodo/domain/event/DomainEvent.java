package com.calendartodo.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * 领域事件基类
 * 所有领域事件的父类，提供通用属性
 *
 * @author lvdaxianerplus
 * @date 2026-04-17
 */
public abstract class DomainEvent {

    private final UUID eventId;
    private final Instant occurredOn;

    protected DomainEvent() {
        this.eventId = UUID.randomUUID();
        this.occurredOn = Instant.now();
    }

    /**
     * 获取事件ID
     *
     * @return 事件ID
     */
    public UUID getEventId() {
        return eventId;
    }

    /**
     * 获取事件发生时间
     *
     * @return 事件发生时间
     */
    public Instant getOccurredOn() {
        return occurredOn;
    }
}