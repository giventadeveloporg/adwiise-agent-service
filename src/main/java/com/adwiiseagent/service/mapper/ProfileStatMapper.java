package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.ProfileStat;
import com.adwiiseagent.service.dto.ProfileStatDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfileStatMapper extends EntityMapper<ProfileStatDTO, ProfileStat> {}
