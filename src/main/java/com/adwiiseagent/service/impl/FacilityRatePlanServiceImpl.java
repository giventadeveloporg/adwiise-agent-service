package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.FacilityRatePlan;
import com.adwiiseagent.repository.FacilityRatePlanRepository;
import com.adwiiseagent.service.FacilityRatePlanService;
import com.adwiiseagent.service.dto.FacilityRatePlanDTO;
import com.adwiiseagent.service.mapper.FacilityRatePlanMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FacilityRatePlanServiceImpl implements FacilityRatePlanService {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityRatePlanServiceImpl.class);
    private final FacilityRatePlanRepository repository;
    private final FacilityRatePlanMapper mapper;

    public FacilityRatePlanServiceImpl(FacilityRatePlanRepository repository, FacilityRatePlanMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public FacilityRatePlanDTO save(FacilityRatePlanDTO dto) {
        LOG.debug("Request to save FacilityRatePlan : {}", dto);
        FacilityRatePlan entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public FacilityRatePlanDTO update(FacilityRatePlanDTO dto) {
        LOG.debug("Request to update FacilityRatePlan : {}", dto);
        FacilityRatePlan entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public Optional<FacilityRatePlanDTO> partialUpdate(FacilityRatePlanDTO dto) {
        LOG.debug("Request to partially update FacilityRatePlan : {}", dto);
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
    public Optional<FacilityRatePlanDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
