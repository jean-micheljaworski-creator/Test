package com.freschesolutions.custordmng.mapper.distributor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.distributor.DistributorDto;
import com.freschesolutions.custordmng.entity.DistsEntity;

@Component
public class DistributorMapper {

    private static final Logger log = LoggerFactory.getLogger(DistributorMapper.class);

    public DistributorDto toDto(DistsEntity entity) {
        if (entity == null) {
            return null;
        }
        DistributorDto dto = new DistributorDto();
        dto.setDistributionCode(entity.getDistributionCode());
        dto.setDescription(entity.getDescription());
        return dto;
    }
}
