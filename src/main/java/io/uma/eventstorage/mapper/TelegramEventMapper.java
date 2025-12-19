package io.uma.eventstorage.mapper;

import io.uma.eventstorage.dto.NewTelegramEventDto;
import io.uma.eventstorage.dto.TelegramEventDto;
import io.uma.eventstorage.model.TelegramEvent;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TelegramEventMapper {

    TelegramEvent toEntity(NewTelegramEventDto dto);

    TelegramEventDto toDto(TelegramEvent entity);
}