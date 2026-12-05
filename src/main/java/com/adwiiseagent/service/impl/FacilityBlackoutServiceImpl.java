package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.FacilityBlackout;
import com.adwiiseagent.repository.FacilityBlackoutRepository;
import com.adwiiseagent.service.FacilityBlackoutService;
import com.adwiiseagent.service.dto.FacilityBlackoutDTO;
import com.adwiiseagent.service.mapper.FacilityBlackoutMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FacilityBlackoutServiceImpl implements FacilityBlackoutService {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityBlackoutServiceImpl.class);
    private final FacilityBlackoutRepository repository;
    private final FacilityBlackoutMapper mapper;

    public FacilityBlackoutServiceImpl(FacilityBlackoutRepository repository, FacilityBlackoutMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public FacilityBlackoutDTO save(FacilityBlackoutDTO dto) {
        LOG.debug("Request to save FacilityBlackout : {}", dto);
        FacilityBlackout entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public FacilityBlackoutDTO update(FacilityBlackoutDTO dto) {
        LOG.debug("Request to update FacilityBlackout : {}", dto);
        FacilityBlackout entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public Optional<FacilityBlackoutDTO> partialUpdate(FacilityBlackoutDTO dto) {
        LOG.debug("Request to partially update FacilityBlackout : {}", dto);
        return repository
            .findById(dto.getId())
            .map(existing -> {
                mapper.partialUpdate(existing, dto);
                return existing;
            })
            .map(repository::save)
            .map(mapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<FacilityBlackoutDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
