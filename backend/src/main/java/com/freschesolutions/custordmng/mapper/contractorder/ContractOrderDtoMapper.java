package com.freschesolutions.custordmng.mapper.contractorder;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.contractorder.ContractOrderCreateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderListItemDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderUpdateRequestDto;
import com.freschesolutions.custordmng.entity.ConhdrEntity;
import com.freschesolutions.custordmng.entity.Conhdrl1Entity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.OrdstsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@Component
public class ContractOrderDtoMapper {

    private static final Logger log = LoggerFactory.getLogger(ContractOrderDtoMapper.class);

    private static final String STATUS_DESCRIPTION_FALLBACK = "--------------------";
    private static final String REP_NAME_FALLBACK = "----------------------------------";

    /**
     * Maps a ConhdrEntity (with optional reference lookups) to a full ContractOrderDto.
     * Used by getContractOrder, createContractOrder, and updateContractOrder.
     */
    public ContractOrderDto toDto(ConhdrEntity entity, OrdstsEntity ordsts, SlmenEntity slmen, CustsEntity custs) {
        ContractOrderDto dto = new ContractOrderDto();
        dto.setContractNumber(entity.getContractNumber());
        dto.setDebtorCode(entity.getDebtorCode());
        dto.setCustomerName(custs != null ? custs.getName() : null);
        dto.setCustomerReference(entity.getCustomerReference());
        dto.setContractDate(entity.getContractDate());
        dto.setStatus(entity.getStatus());
        dto.setStatusDescription(ordsts != null ? ordsts.getDescription() : STATUS_DESCRIPTION_FALLBACK);
        dto.setRepCode(entity.getRepCode());
        dto.setRepresentativeName(slmen != null ? slmen.getFullName() : REP_NAME_FALLBACK);
        dto.setContractValue(
                entity.getContractValue() != null ? entity.getContractValue().doubleValue() : 0.0);
        dto.setAddressLine1(entity.getAddressLine1());
        dto.setAddressLine2(entity.getAddressLine2());
        dto.setAddressLine3(entity.getAddressLine3());
        dto.setAddressLine4(entity.getAddressLine4());
        dto.setPostCode(entity.getPostCode());
        dto.setCountry(entity.getCountry());
        return dto;
    }

    /**
     * Maps a Conhdrl1Entity (with optional reference lookups) to a ContractOrderListItemDto.
     * Used by listContractOrders for each row in the paged list.
     */
    public ContractOrderListItemDto toListItemDto(Conhdrl1Entity entity, OrdstsEntity ordsts, CustsEntity custs) {
        ContractOrderListItemDto dto = new ContractOrderListItemDto();
        dto.setContractNumber(entity.getContractNumber());
        dto.setDebtorCode(entity.getDebtorCode());
        dto.setCustomerName(custs != null ? custs.getName() : null);
        dto.setCustomerReference(entity.getCustomerReference());
        dto.setContractDate(entity.getContractDate());
        dto.setStatus(entity.getStatus());
        dto.setStatusDescription(ordsts != null ? ordsts.getDescription() : STATUS_DESCRIPTION_FALLBACK);
        dto.setContractValue(
                entity.getContractValue() != null ? entity.getContractValue().doubleValue() : 0.0);
        return dto;
    }

    /**
     * Builds a new ConhdrEntity from a ContractOrderCreateRequestDto.
     * Used by createContractOrder.
     */
    public ConhdrEntity toEntity(ContractOrderCreateRequestDto request) {
        ConhdrEntity entity = new ConhdrEntity();
        entity.setContractNumber(request.getContractNumber());
        entity.setDebtorCode(request.getDebtorCode());
        entity.setCustomerReference(request.getCustomerReference() != null ? request.getCustomerReference() : "");
        entity.setContractDate(request.getContractDate() != null ? request.getContractDate() : LocalDate.now());
        entity.setStatus(request.getStatus());
        entity.setRepCode(request.getRepCode());
        entity.setContractValue(
                request.getContractValue() != null
                        ? java.math.BigDecimal.valueOf(request.getContractValue())
                        : java.math.BigDecimal.ZERO);
        entity.setAddressLine1(request.getAddressLine1() != null ? request.getAddressLine1() : "");
        entity.setAddressLine2(request.getAddressLine2() != null ? request.getAddressLine2() : "");
        entity.setAddressLine3(request.getAddressLine3() != null ? request.getAddressLine3() : "");
        entity.setAddressLine4(request.getAddressLine4() != null ? request.getAddressLine4() : "");
        entity.setPostCode(request.getPostCode() != null ? request.getPostCode() : "");
        entity.setCountry(request.getCountry() != null ? request.getCountry() : "");
        return entity;
    }

    /**
     * Applies fields from a ContractOrderUpdateRequestDto onto an existing entity in-place.
     * The contractNumber is NOT changed — it is the key and comes from the path parameter.
     * Used by updateContractOrder after the entity has been re-read under pessimistic lock.
     */
    public void applyUpdate(ContractOrderUpdateRequestDto request, ConhdrEntity entity) {
        entity.setDebtorCode(request.getDebtorCode());
        entity.setCustomerReference(request.getCustomerReference() != null ? request.getCustomerReference() : "");
        entity.setContractDate(request.getContractDate());
        entity.setStatus(request.getStatus());
        entity.setRepCode(request.getRepCode());
        entity.setContractValue(
                request.getContractValue() != null
                        ? java.math.BigDecimal.valueOf(request.getContractValue())
                        : java.math.BigDecimal.ZERO);
        entity.setAddressLine1(request.getAddressLine1() != null ? request.getAddressLine1() : "");
        entity.setAddressLine2(request.getAddressLine2() != null ? request.getAddressLine2() : "");
        entity.setAddressLine3(request.getAddressLine3() != null ? request.getAddressLine3() : "");
        entity.setAddressLine4(request.getAddressLine4() != null ? request.getAddressLine4() : "");
        entity.setPostCode(request.getPostCode() != null ? request.getPostCode() : "");
        entity.setCountry(request.getCountry() != null ? request.getCountry() : "");
    }
}
