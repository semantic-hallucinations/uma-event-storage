package io.uma.eventstorage.service;

import io.uma.eventstorage.dto.NewTelegramEventDto;
import io.uma.eventstorage.dto.TelegramEventDto;
import io.uma.eventstorage.exception.ResourceNotFoundException;
import io.uma.eventstorage.mapper.TelegramEventMapper;
import io.uma.eventstorage.model.TelegramEvent;
import io.uma.eventstorage.model.enums.EventType;
import io.uma.eventstorage.repository.TelegramEventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TelegramEventService {

    private final TelegramEventRepository telegramEventRepository;
    private final TelegramEventMapper telegramEventMapper;
    private final Clock clock;

    @Transactional
    public TelegramEventDto saveEvent(NewTelegramEventDto newEventDto) {
        log.info("Saving event for user: {}, type: {}", newEventDto.telegramUserId(), newEventDto.type());

        TelegramEvent entity = telegramEventMapper.toEntity(newEventDto);
        entity.setCreatedAt(LocalDateTime.now(clock));
        TelegramEvent savedEntity = telegramEventRepository.save(entity);

        return telegramEventMapper.toDto(savedEntity);
    }

    @Transactional(readOnly = true)
    public Page<TelegramEventDto> getFullHistory(Long telegramUserId, int page, int size) {
        log.info("get history for user: {}, page: {}, size: {}", telegramUserId, page, size);
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        return telegramEventRepository.findByTelegramUserId(telegramUserId, pageable)
                .map(telegramEventMapper::toDto);
    }


    @Transactional(readOnly = true)
    public List<TelegramEventDto> getContextForLLM(Long telegramUserId, int limit) {
        log.info("Get context for llm for user: {}, limit: {}", telegramUserId, limit);
        List<EventType> meaningfulTypes = List.of(
                EventType.MESSAGE,
                EventType.COMMAND
        );

        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"));

        List<TelegramEvent> rawHistory = telegramEventRepository.findByTelegramUserIdAndTypeIn(
                telegramUserId,
                meaningfulTypes,
                pageable
        );

        Collections.reverse(rawHistory);

        return rawHistory.stream()
                .map(telegramEventMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TelegramEventDto> findMessagesByKeyword(Long telegramUserId, String keyword) {
        log.info("find messages for user: {}, keyword: {}", telegramUserId, keyword);
        return telegramEventRepository.findByTelegramUserIdAndContentContainingIgnoreCase(telegramUserId, keyword)
                .stream()
                .map(telegramEventMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public long getEventsCountSince(Long telegramUserId, LocalDateTime sinceDate) {
        log.info("get events for user: {}, since: {}", telegramUserId, sinceDate);
        return telegramEventRepository.countByTelegramUserIdAndCreatedAtAfter(telegramUserId, sinceDate);
    }

    @Transactional(readOnly = true)
    public boolean isUserKnown(Long telegramUserId) {
        log.info("isUserKnown for user: {}", telegramUserId);
        return telegramEventRepository.existsByTelegramUserId(telegramUserId);
    }

    @Transactional(readOnly = true)
    public TelegramEventDto getEventById(UUID id) {
        log.info("get event by id: {}", id);
        return telegramEventRepository.findById(id)
                .map(telegramEventMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
    }
}