package io.uma.eventstorage.dto;


import io.uma.eventstorage.model.enums.EventInitiator;
import io.uma.eventstorage.model.enums.EventType;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;


public record TelegramEventDto(
        UUID id,
        Long telegramUserId,
        EventInitiator initiator,
        EventType type,
        String content,
        Map<String, Object> metaData,
        LocalDateTime createdAt
) implements Serializable {
}