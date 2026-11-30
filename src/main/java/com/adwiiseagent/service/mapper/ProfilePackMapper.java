package com.adwiiseagent.service.mapper;

import com.adwiiseagent.domain.ProfilePack;
import com.adwiiseagent.service.dto.ProfilePackDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProfilePackMapper extends EntityMapper<ProfilePackDTO, ProfilePack> {}
