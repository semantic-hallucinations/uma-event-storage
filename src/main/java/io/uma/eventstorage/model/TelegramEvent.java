package io.uma.eventstorage.model;

import io.uma.eventstorage.model.enums.EventInitiator;
import io.uma.eventstorage.model.enums.EventType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "telegram_events")
public class TelegramEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    @Setter(AccessLevel.NONE)
    private UUID id;

    @Column(name = "telegram_user_id", nullable = false)
    private Long telegramUserId; //every event in telegram is related to some user: message and answers from rag

    @Enumerated(EnumType.STRING)
    @Column(name = "initiator", length = 50, nullable = false)
    private EventInitiator initiator;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", length = 50, nullable = false)
    private EventType type;

    @Column(name = "content", columnDefinition = "text")
    private String content;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "meta_data", columnDefinition = "jsonb")
    private Map<String, Object> metaData;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}