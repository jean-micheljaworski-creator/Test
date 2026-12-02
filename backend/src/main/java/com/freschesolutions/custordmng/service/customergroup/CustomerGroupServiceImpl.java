package com.freschesolutions.custordmng.service.customergroup;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupDto;
import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupPagedListDto;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.exception.business.BusinessRuleException;
import com.freschesolutions.custordmng.mapper.customergroup.CustomerGroupDtoMapper;
import com.freschesolutions.custordmng.repository.CusgrpRepository;

@Service
@Transactional
public class CustomerGroupServiceImpl implements CustomerGroupService {

    // Original program name
    private static final String PROGRAM_NAME = "CUSGRSEL";

    private static final Logger log = LoggerFactory.getLogger(CustomerGroupServiceImpl.class);

    /** Default sort field when no valid sort parameter is provided. */
    private static final String DEFAULT_SORT_FIELD = "customerGroupCode";

    private final CusgrpRepository cusgrpRepository;
    private final CustomerGroupDtoMapper customerGroupDtoMapper;

    public CustomerGroupServiceImpl(CusgrpRepository cusgrpRepository, CustomerGroupDtoMapper customerGroupDtoMapper) {
        this.cusgrpRepository = cusgrpRepository;
        this.customerGroupDtoMapper = customerGroupDtoMapper;
    }

    @Override
    public CustomerGroupPagedListDto listCustomerGroups(Integer page, Integer size, String sort) {
        int pageNumber = (page != null) ? page : 0;
        int pageSize = (size != null) ? size : 20;

        Sort sortOrder = buildSort(sort);
        PageRequest pageRequest = PageRequest.of(pageNumber, pageSize, sortOrder);

        Page<CusgrpEntity> resultPage = cusgrpRepository.findAllCustomerGroups(pageRequest);

        List<CustomerGroupDto> items = resultPage.getContent().stream()
                .map(customerGroupDtoMapper::toDto)
                .collect(Collectors.toList());

        CustomerGroupPagedListDto dto = new CustomerGroupPagedListDto();
        dto.setItems(items);
        dto.setTotalElements(resultPage.getTotalElements());
        dto.setTotalPages(resultPage.getTotalPages());
        dto.setPage(resultPage.getNumber());
        dto.setSize(resultPage.getSize());
        return dto;
    }

    @Override
    public CustomerGroupDto getCustomerGroup(String customerGroupCode) {
        Optional<CusgrpEntity> entityOpt = cusgrpRepository.findById(customerGroupCode);
        CusgrpEntity entity = entityOpt.orElseThrow(
                () -> new BusinessRuleException("Customer group not found: " + customerGroupCode));
        return customerGroupDtoMapper.toDto(entity);
    }

    /**
     * Parses the optional sort parameter from the API contract into a Spring Sort object.
     * Format: "property" or "property,asc" or "property,desc" (case-insensitive direction).
     * If the sort string is null, blank, or specifies an unrecognised field name, the default
     * sort of customerGroupCode ASC is applied (matching the legacy program's *LOVAL ascending
     * key-order read of CUSGRP via SETLL + READ(N)).
     */
    private Sort buildSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return Sort.by(Sort.Direction.ASC, DEFAULT_SORT_FIELD);
        }

        String[] parts = sort.split(",");
        String field = parts[0].trim();
        Sort.Direction direction = Sort.Direction.ASC;

        if (parts.length > 1) {
            String dir = parts[1].trim();
            if ("desc".equalsIgnoreCase(dir)) {
                direction = Sort.Direction.DESC;
            }
        }

        // Only "customerGroupCode" and "description" are valid sortable entity fields.
        // Any other value falls back to the default to prevent JPQL injection via field names.
        if (!field.equals("customerGroupCode") && !field.equals("description")) {
            field = DEFAULT_SORT_FIELD;
            direction = Sort.Direction.ASC;
        }

        return Sort.by(direction, field);
    }
}
