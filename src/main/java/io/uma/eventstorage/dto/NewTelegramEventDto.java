package io.uma.eventstorage.dto;


import io.uma.eventstorage.model.enums.EventInitiator;
import io.uma.eventstorage.model.enums.EventType;
import jakarta.validation.constraints.NotNull;

import java.io.Serializable;
import java.util.Map;


public record NewTelegramEventDto(
        @NotNull(message = "Telegram User ID is required")
        Long telegramUserId,

        @NotNull(message = "Initiator is required")
        EventInitiator initiator,

        @NotNull(message = "Event Type is required")
        EventType type,

        String content,

        Map<String, Object> metaData
) implements Serializable {
}