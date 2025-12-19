package io.uma.eventstorage.repository;


import io.uma.eventstorage.model.TelegramEvent;
import io.uma.eventstorage.model.enums.EventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Repository
public interface TelegramEventRepository extends JpaRepository<TelegramEvent, UUID> {

    /**
     * 1. Основной метод для получения истории чата.
     * Возвращает список событий для конкретного юзера.
     * Используй Pageable, чтобы вернуть, например, последние 10 сообщений.*/
    Page<TelegramEvent> findByTelegramUserId(Long telegramUserId, Pageable pageable);

    /**
     * 2. "Чистая" история для контекста LLM.
     * Позволяет отфильтровать системные логи и ошибки, оставив только MESSAGE и COMMAND.
     * * @param types список типов, которые нам нужны (например, MESSAGE)
     */
    List<TelegramEvent> findByTelegramUserIdAndTypeIn(Long telegramUserId, Collection<EventType> types, Pageable pageable);

    /**
     * 3. Поиск по содержимому (простой).
     * Если нужно найти, спрашивал ли юзер когда-то про "расписание".
     */
    List<TelegramEvent> findByTelegramUserIdAndContentContainingIgnoreCase(Long telegramUserId, String keyword);

    /**
     * 4. Аналитика: Количество событий за определенный период.
     * Например: "Сколько сообщений написал юзер за последние сутки?"
     */
    long countByTelegramUserIdAndCreatedAtAfter(Long telegramUserId, LocalDateTime date);

    /**
     * 5. Аналитика: Проверка на первое сообщение.
     * Если count == 0, значит юзер пишет впервые (можно кинуть приветствие).
     */
    boolean existsByTelegramUserId(Long telegramUserId);
}