package io.uma.eventstorage.controller;

import io.uma.eventstorage.dto.NewTelegramEventDto;
import io.uma.eventstorage.dto.TelegramEventDto;
import io.uma.eventstorage.service.TelegramEventService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/events/telegram")
@RequiredArgsConstructor
@Slf4j
public class EventController {
    private final TelegramEventService telegramEventService;

    /**
     * 1. Сохранение нового события.
     * Используется n8n или ботом после/до отправки сообщения.
     */

    @PostMapping
    public ResponseEntity<TelegramEventDto> createEvent(@RequestBody @Valid NewTelegramEventDto newEventDto,
                                                        HttpServletRequest request) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        TelegramEventDto savedEvent = telegramEventService.saveEvent(newEventDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedEvent);
    }

    /**
     * 2. Получение контекста для RAG / LLM.
     * Возвращает последние N сообщений в хронологическом порядке (от старых к новым).
     * Пример: GET /api/events/context/12345?limit=15
     */
    @GetMapping("/context/{telegramUserId}")
    public ResponseEntity<List<TelegramEventDto>> getContextForLLM(
            @PathVariable Long telegramUserId,
            @RequestParam(defaultValue = "10") int limit,
            HttpServletRequest request
    ) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.ok(telegramEventService.getContextForLLM(telegramUserId, limit));
    }

    /**
     * 3. Полная история сообщений пользователя (с пагинацией).
     * Пример: GET /api/events/history/12345?page=0&size=20
     */
    @GetMapping("/history/{telegramUserId}")
    public ResponseEntity<Page<TelegramEventDto>> getFullHistory(
            @PathVariable Long telegramUserId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request
    ) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.ok(telegramEventService.getFullHistory(telegramUserId, page, size));
    }

    /**
     * 4. Поиск конкретного события по ID (UUID).
     */
    @GetMapping("/{id}")
    public ResponseEntity<TelegramEventDto> getEventById(@PathVariable UUID id,
                                                         HttpServletRequest request) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.ok(telegramEventService.getEventById(id));
    }

    /**
     * 5. Поиск сообщений по ключевому слову.
     * Пример: GET /api/events/search?userId=12345&keyword=расписание
     */
    @GetMapping("/search")
    public ResponseEntity<List<TelegramEventDto>> searchEvents(
            @RequestParam Long userId,
            @RequestParam String keyword,
            HttpServletRequest request
    ) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.ok(telegramEventService.findMessagesByKeyword(userId, keyword));
    }

    /**
     * 6. Проверка, существует ли пользователь (писал ли он хоть раз).
     */
    @GetMapping("/exists/{telegramUserId}")
    public ResponseEntity<Boolean> checkUserExists(@PathVariable Long telegramUserId,
                                                   HttpServletRequest request) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.ok(telegramEventService.isUserKnown(telegramUserId));
    }

    /**
     * 7. Аналитика: Количество событий с определенной даты.
     * Пример даты: 2023-10-05T12:00:00
     */
    @GetMapping("/stats/{telegramUserId}/count")
    public ResponseEntity<Long> getEventsCount(
            @PathVariable Long telegramUserId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime since,
            HttpServletRequest request
    ) {
        log.info("Incoming Request: {} {}", request.getMethod(), request.getRequestURI());
        return ResponseEntity.ok(telegramEventService.getEventsCountSince(telegramUserId, since));
    }
}