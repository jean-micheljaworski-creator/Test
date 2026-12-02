package com.freschesolutions.custordmng.mapper.customergroup;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupDto;
import com.freschesolutions.custordmng.entity.CusgrpEntity;

@Component
public class CustomerGroupDtoMapper {

    private static final Logger log = LoggerFactory.getLogger(CustomerGroupDtoMapper.class);

    public CustomerGroupDto toDto(CusgrpEntity entity) {
        if (entity == null) {
            return null;
        }

        CustomerGroupDto dto = new CustomerGroupDto();
        dto.setCustomerGroupCode(entity.getCustomerGroupCode());
        dto.setDescription(entity.getDescription());
        return dto;
    }
}
