package com.freschesolutions.custordmng.mapper.salesperson;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.salesperson.SalespersonDto;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@Component
public class SalespersonDtoMapper {

    private static final Logger log = LoggerFactory.getLogger(SalespersonDtoMapper.class);

    /**
     * Maps a SlmenEntity to a SalespersonDto.
     * Both fields are String with nullable=false; no null checks are required for them.
     * Returns null when the entity itself is null.
     */
    public SalespersonDto toDto(SlmenEntity entity) {
        if (entity == null) {
            return null;
        }
        SalespersonDto dto = new SalespersonDto();
        dto.setPersonId(entity.getPersonId());
        dto.setFullName(entity.getFullName());
        return dto;
    }
}
