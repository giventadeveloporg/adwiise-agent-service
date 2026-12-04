package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.EventManualPaymentMethod;
import com.adwiiseagent.service.dto.EventManualPaymentMethodDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper for {@link EventManualPaymentMethod} and {@link EventManualPaymentMethodDTO}.
 */
@Mapper(componentModel = "spring")
public interface EventManualPaymentMethodMapper extends EntityMapper<EventManualPaymentMethodDTO, EventManualPaymentMethod> {
    @Override
    @Mapping(target = "source", constant = "EVENT")
    EventManualPaymentMethodDTO toDto(EventManualPaymentMethod entity);
}
