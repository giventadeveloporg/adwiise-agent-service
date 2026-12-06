package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.FacilitySpace;
import com.adwiiseagent.repository.FacilitySpaceRepository;
import com.adwiiseagent.service.FacilitySpaceService;
import com.adwiiseagent.service.dto.FacilitySpaceDTO;
import com.adwiiseagent.service.mapper.FacilitySpaceMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FacilitySpaceServiceImpl implements FacilitySpaceService {

    private static final Logger LOG = LoggerFactory.getLogger(FacilitySpaceServiceImpl.class);
    private final FacilitySpaceRepository repository;
    private final FacilitySpaceMapper mapper;

    public FacilitySpaceServiceImpl(FacilitySpaceRepository repository, FacilitySpaceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public FacilitySpaceDTO save(FacilitySpaceDTO dto) {
        LOG.debug("Request to save FacilitySpace : {}", dto);
        FacilitySpace entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        if (entity.getPaymentFlowMode() == null) {
            entity.setPaymentFlowMode(com.adwiiseagent.domain.enumeration.PaymentFlowMode.OFF);
        }
        if (entity.getManualPaymentEnabled() == null) {
            entity.setManualPaymentEnabled(false);
        }
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public FacilitySpaceDTO update(FacilitySpaceDTO dto) {
        LOG.debug("Request to update FacilitySpace : {}", dto);
        FacilitySpace entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public Optional<FacilitySpaceDTO> partialUpdate(FacilitySpaceDTO dto) {
        LOG.debug("Request to partially update FacilitySpace : {}", dto);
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
    public Optional<FacilitySpaceDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
