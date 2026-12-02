package com.freschesolutions.custordmng.mapper.customerdetail;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailCustomerGroupDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailCustomerGroupPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDistributorDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDistributorPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailProspectCustomerDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailProspectCustomerPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailSalespersonDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailSalespersonPagedListDto;
import com.freschesolutions.custordmng.entity.Cusfl3Entity;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@Component
public class CustomerDetailReferenceMapper {

    private static final Logger log = LoggerFactory.getLogger(CustomerDetailReferenceMapper.class);

    // ── Customer Group ──────────────────────────────────────────────────────

    public CustomerDetailCustomerGroupDto toCustomerGroupDto(CusgrpEntity entity) {
        CustomerDetailCustomerGroupDto dto = new CustomerDetailCustomerGroupDto();
        dto.setCustomerGroupCode(entity.getCustomerGroupCode());
        dto.setDescription(entity.getDescription());
        return dto;
    }

    public CustomerDetailCustomerGroupPagedListDto toCustomerGroupPagedListDto(Page<CusgrpEntity> page) {
        List<CustomerDetailCustomerGroupDto> items =
                page.getContent().stream().map(this::toCustomerGroupDto).collect(Collectors.toList());

        CustomerDetailCustomerGroupPagedListDto dto = new CustomerDetailCustomerGroupPagedListDto();
        dto.setItems(items);
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        dto.setPage(page.getNumber());
        dto.setSize(page.getSize());
        return dto;
    }

    // ── Salesperson ─────────────────────────────────────────────────────────

    public CustomerDetailSalespersonDto toSalespersonDto(SlmenEntity entity) {
        CustomerDetailSalespersonDto dto = new CustomerDetailSalespersonDto();
        dto.setPersonId(entity.getPersonId());
        dto.setFullName(entity.getFullName());
        return dto;
    }

    public CustomerDetailSalespersonPagedListDto toSalespersonPagedListDto(Page<SlmenEntity> page) {
        List<CustomerDetailSalespersonDto> items =
                page.getContent().stream().map(this::toSalespersonDto).collect(Collectors.toList());

        CustomerDetailSalespersonPagedListDto dto = new CustomerDetailSalespersonPagedListDto();
        dto.setItems(items);
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        dto.setPage(page.getNumber());
        dto.setSize(page.getSize());
        return dto;
    }

    // ── Distributor ─────────────────────────────────────────────────────────

    public CustomerDetailDistributorDto toDistributorDto(DistsEntity entity) {
        CustomerDetailDistributorDto dto = new CustomerDetailDistributorDto();
        dto.setDistributionCode(entity.getDistributionCode());
        dto.setDescription(entity.getDescription());
        return dto;
    }

    public CustomerDetailDistributorPagedListDto toDistributorPagedListDto(Page<DistsEntity> page) {
        List<CustomerDetailDistributorDto> items =
                page.getContent().stream().map(this::toDistributorDto).collect(Collectors.toList());

        CustomerDetailDistributorPagedListDto dto = new CustomerDetailDistributorPagedListDto();
        dto.setItems(items);
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        dto.setPage(page.getNumber());
        dto.setSize(page.getSize());
        return dto;
    }

    // ── Prospect/Customer ───────────────────────────────────────────────────

    public CustomerDetailProspectCustomerDto toProspectCustomerDto(Cusfl3Entity entity) {
        CustomerDetailProspectCustomerDto dto = new CustomerDetailProspectCustomerDto();
        // customerNumber is @Id — always populated for a query result row
        dto.setCustomerNumber(entity.getCustomerNumber());
        dto.setCompanyName(entity.getCompanyName());
        return dto;
    }

    public CustomerDetailProspectCustomerPagedListDto toProspectCustomerPagedListDto(Page<Cusfl3Entity> page) {
        List<CustomerDetailProspectCustomerDto> items =
                page.getContent().stream().map(this::toProspectCustomerDto).collect(Collectors.toList());

        CustomerDetailProspectCustomerPagedListDto dto = new CustomerDetailProspectCustomerPagedListDto();
        dto.setItems(items);
        dto.setTotalElements(page.getTotalElements());
        dto.setTotalPages(page.getTotalPages());
        dto.setPage(page.getNumber());
        dto.setSize(page.getSize());
        return dto;
    }
}
