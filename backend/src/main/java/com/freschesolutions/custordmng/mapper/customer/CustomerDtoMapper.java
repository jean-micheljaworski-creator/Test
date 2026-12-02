package com.freschesolutions.custordmng.mapper.customer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.customer.CustomerDto;
import com.freschesolutions.custordmng.dto.customer.CustomerListItemDto;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@Component
public class CustomerDtoMapper {

    private static final Logger log = LoggerFactory.getLogger(CustomerDtoMapper.class);

    /**
     * Maps a fully-retrieved customer entity (and its three looked-up description entities,
     * each of which may be null if not found) to CustomerDto.
     */
    public CustomerDto toDto(CustsEntity entity, CusgrpEntity cusgrp, SlmenEntity slmen, DistsEntity dists) {
        if (entity == null) {
            return null;
        }

        CustomerDto dto = new CustomerDto();

        dto.setCustomerCode(entity.getCustomerCode());
        dto.setName(entity.getName());
        dto.setStatementAccountCode(entity.getStatementAccountCode());
        dto.setRelatedAccountCode(entity.getRelatedAccountCode());
        dto.setTaxRegistration(entity.getTaxRegistration());
        dto.setBankNumber(entity.getBankNumber());
        dto.setBankAccountNumber(entity.getBankAccountNumber());
        dto.setForexCode(entity.getForexCode());
        dto.setCustomerGroupCode(entity.getCustomerGroupCode());
        dto.setRepCode(entity.getRepCode());
        dto.setDistributorCode(entity.getDistributorCode());
        dto.setTermsCode(entity.getTermsCode());
        dto.setCreditLimit(entity.getCreditLimit().doubleValue());
        dto.setSettlementDiscountCode(entity.getSettlementDiscountCode());
        dto.setInterestCode(entity.getInterestCode());
        dto.setCreditGuarantee(entity.getCreditGuarantee());
        dto.setBackOrderStatus(entity.getBackOrderStatus());
        dto.setLanguageCode(entity.getLanguageCode());

        // Temporal fields — always defensive null check
        dto.setDateLoaded(entity.getDateLoaded() != null ? entity.getDateLoaded() : null);
        dto.setModifiedDate(entity.getModifiedDate() != null ? entity.getModifiedDate() : null);
        dto.setLastSaleDate(entity.getLastSaleDate() != null ? entity.getLastSaleDate() : null);

        // Description look-ups from optional associated entities
        dto.setCustomerGroupDescription(cusgrp != null ? cusgrp.getDescription() : null);
        dto.setSalespersonName(slmen != null ? slmen.getFullName() : null);
        dto.setDistributorName(dists != null ? dists.getDescription() : null);

        return dto;
    }

    /**
     * Maps one CustsEntity row to CustomerListItemDto for the paginated list.
     */
    public CustomerListItemDto toListItemDto(CustsEntity entity) {
        if (entity == null) {
            return null;
        }

        CustomerListItemDto dto = new CustomerListItemDto();

        dto.setCustomerCode(entity.getCustomerCode());
        dto.setName(entity.getName());
        dto.setCreditLimit(
                entity.getCreditLimit() != null ? entity.getCreditLimit().doubleValue() : null);
        dto.setLastSaleDate(entity.getLastSaleDate() != null ? entity.getLastSaleDate() : null);

        return dto;
    }
}
