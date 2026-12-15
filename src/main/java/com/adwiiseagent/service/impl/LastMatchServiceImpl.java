package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.LastMatch;
import com.adwiiseagent.errors.BadRequestAlertException;
import com.adwiiseagent.repository.LastMatchRepository;
import com.adwiiseagent.service.LastMatchService;
import com.adwiiseagent.service.dto.LastMatchDTO;
import com.adwiiseagent.service.mapper.LastMatchMapper;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.adwiiseagent.domain.LastMatch}.
 */
@Service
@Transactional
public class LastMatchServiceImpl implements LastMatchService {

    private static final Logger LOG = LoggerFactory.getLogger(LastMatchServiceImpl.class);

    private final LastMatchRepository lastMatchRepository;

    private final LastMatchMapper lastMatchMapper;

    public LastMatchServiceImpl(LastMatchRepository lastMatchRepository, LastMatchMapper lastMatchMapper) {
        this.lastMatchRepository = lastMatchRepository;
        this.lastMatchMapper = lastMatchMapper;
    }

    @Override
    public LastMatchDTO save(LastMatchDTO lastMatchDTO) {
        LOG.debug("Request to save LastMatch : {}", lastMatchDTO);
        normalizeTimeZone(lastMatchDTO);
        LastMatch lastMatch = lastMatchMapper.toEntity(lastMatchDTO);

        if (lastMatch.getId() != null) {
            LOG.warn("LastMatch has ID {} set during create operation. Clearing ID to force sequence generation.", lastMatch.getId());
            lastMatch.setId(null);
        }

        lastMatch = lastMatchRepository.save(lastMatch);
        return lastMatchMapper.toDto(lastMatch);
    }

    @Override
    public LastMatchDTO update(LastMatchDTO lastMatchDTO) {
        LOG.debug("Request to update LastMatch : {}", lastMatchDTO);
        normalizeTimeZone(lastMatchDTO);
        LastMatch lastMatch = lastMatchMapper.toEntity(lastMatchDTO);
        lastMatch = lastMatchRepository.save(lastMatch);
        return lastMatchMapper.toDto(lastMatch);
    }

    @Override
    public Optional<LastMatchDTO> partialUpdate(LastMatchDTO lastMatchDTO) {
        LOG.debug("Request to partially update LastMatch : {}", lastMatchDTO);
        normalizeTimeZone(lastMatchDTO);

        return lastMatchRepository
            .findById(lastMatchDTO.getId())
            .map(existingLastMatch -> {
                lastMatchMapper.partialUpdate(existingLastMatch, lastMatchDTO);
                return existingLastMatch;
            })
            .map(lastMatchRepository::save)
            .map(lastMatchMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<LastMatchDTO> findOne(Long id) {
        LOG.debug("Request to get LastMatch : {}", id);
        return lastMatchRepository.findById(id).map(lastMatchMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete LastMatch : {}", id);
        lastMatchRepository.deleteById(id);
    }

    /**
     * Blank time zone becomes null; anything else must be a valid IANA zone id (400 timezoneinvalid otherwise).
     */
    private static void normalizeTimeZone(LastMatchDTO dto) {
        String zone = dto.getTimeZone();
        if (zone == null) {
            return;
        }
        String trimmed = zone.trim();
        if (trimmed.isEmpty()) {
            dto.setTimeZone(null);
            return;
        }
        try {
            dto.setTimeZone(ZoneId.of(trimmed).getId());
        } catch (DateTimeException e) {
            throw new BadRequestAlertException("Invalid time zone: " + trimmed, "lastMatch", "timezoneinvalid");
        }
    }
}
