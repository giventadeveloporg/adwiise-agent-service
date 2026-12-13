package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.EventPoll;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.EventPollRepository;
import com.adwiiseagent.service.EventPollService;
import com.adwiiseagent.service.dto.EventPollDTO;
import com.adwiiseagent.service.mapper.EventPollMapper;
import com.adwiiseagent.service.validation.EventSlugs;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.adwiiseagent.domain.EventPoll}.
 */
@Service
@Transactional
public class EventPollServiceImpl implements EventPollService {

    private final Logger log = LoggerFactory.getLogger(EventPollServiceImpl.class);

    private final EventPollRepository eventPollRepository;

    private final EventPollMapper eventPollMapper;

    public EventPollServiceImpl(EventPollRepository eventPollRepository, EventPollMapper eventPollMapper) {
        this.eventPollRepository = eventPollRepository;
        this.eventPollMapper = eventPollMapper;
    }

    @Override
    public EventPollDTO save(EventPollDTO eventPollDTO) {
        log.debug("Request to save EventPoll : {}", eventPollDTO);
        EventPoll eventPoll = eventPollMapper.toEntity(eventPollDTO);
        assignSlug(eventPoll);
        eventPoll = eventPollRepository.save(eventPoll);
        return eventPollMapper.toDto(eventPoll);
    }

    @Override
    public EventPollDTO update(EventPollDTO eventPollDTO) {
        log.debug("Request to update EventPoll : {}", eventPollDTO);
        EventPoll eventPoll = eventPollMapper.toEntity(eventPollDTO);
        assignSlug(eventPoll);
        eventPoll = eventPollRepository.save(eventPoll);
        return eventPollMapper.toDto(eventPoll);
    }

    @Override
    public Optional<EventPollDTO> partialUpdate(EventPollDTO eventPollDTO) {
        log.debug("Request to partially update EventPoll : {}", eventPollDTO);

        return eventPollRepository
            .findById(eventPollDTO.getId())
            .map(existingEventPoll -> {
                eventPollMapper.partialUpdate(existingEventPoll, eventPollDTO);
                assignSlug(existingEventPoll);
                return existingEventPoll;
            })
            .map(eventPollRepository::save)
            .map(eventPollMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EventPollDTO> findAll(Pageable pageable) {
        log.debug("Request to get all EventPolls");
        return eventPollRepository.findAll(pageable).map(eventPollMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EventPollDTO> findOne(Long id) {
        log.debug("Request to get EventPoll : {}", id);
        return eventPollRepository.findById(id).map(eventPollMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        log.debug("Request to delete EventPoll : {}", id);
        eventPollRepository.deleteById(id);
    }

    /**
     * Readable share-link slug (/polls/{slug}). Blank -> generated from the title and made unique
     * within the tenant (-2, -3, ...). An admin-entered slug is normalized; if another poll of the
     * same tenant already uses it, the request is rejected.
     */
    private void assignSlug(EventPoll eventPoll) {
        String tenantId = eventPoll.getTenantId();
        Long id = eventPoll.getId();
        String requested = EventSlugs.normalize(eventPoll.getSlug());
        if (requested != null) {
            if (eventPollRepository.existsSlugInTenant(tenantId, requested, id)) {
                throw new BadRequestAlertException(
                    "Share link '" + requested + "' is already used by another poll",
                    "eventPoll",
                    "slugexists"
                );
            }
            eventPoll.setSlug(requested);
            return;
        }
        String base = EventSlugs.normalize(eventPoll.getTitle());
        if (base == null) {
            base = "poll";
        }
        String candidate = base;
        int n = 2;
        while (eventPollRepository.existsSlugInTenant(tenantId, candidate, id)) {
            candidate = EventSlugs.withSuffix(base, n++);
        }
        eventPoll.setSlug(candidate);
    }
}
