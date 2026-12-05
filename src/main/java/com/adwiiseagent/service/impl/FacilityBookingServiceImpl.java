package com.adwiiseagent.service.impl;

import com.adwiiseagent.domain.FacilityBooking;
import com.adwiiseagent.repository.FacilityBookingRepository;
import com.adwiiseagent.service.FacilityBookingService;
import com.adwiiseagent.service.dto.FacilityBookingDTO;
import com.adwiiseagent.service.mapper.FacilityBookingMapper;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FacilityBookingServiceImpl implements FacilityBookingService {

    private static final Logger LOG = LoggerFactory.getLogger(FacilityBookingServiceImpl.class);
    private final FacilityBookingRepository repository;
    private final FacilityBookingMapper mapper;

    public FacilityBookingServiceImpl(FacilityBookingRepository repository, FacilityBookingMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public FacilityBookingDTO save(FacilityBookingDTO dto) {
        LOG.debug("Request to save FacilityBooking : {}", dto);
        FacilityBooking entity = mapper.toEntity(dto);
        if (entity.getId() != null) entity.setId(null);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public FacilityBookingDTO update(FacilityBookingDTO dto) {
        LOG.debug("Request to update FacilityBooking : {}", dto);
        FacilityBooking entity = mapper.toEntity(dto);
        entity = repository.save(entity);
        return mapper.toDto(entity);
    }

    @Override
    public Optional<FacilityBookingDTO> partialUpdate(FacilityBookingDTO dto) {
        LOG.debug("Request to partially update FacilityBooking : {}", dto);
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
    public Optional<FacilityBookingDTO> findOne(Long id) {
        return repository.findById(id).map(mapper::toDto);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
