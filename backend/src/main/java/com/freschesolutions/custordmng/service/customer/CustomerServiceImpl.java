package com.freschesolutions.custordmng.service.customer;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.custordmng.dto.customer.CustomerCreateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerDto;
import com.freschesolutions.custordmng.dto.customer.CustomerListItemDto;
import com.freschesolutions.custordmng.dto.customer.CustomerPagedListDto;
import com.freschesolutions.custordmng.dto.customer.CustomerUpdateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerValidationResultDto;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;
import com.freschesolutions.custordmng.exception.business.BusinessRuleException;
import com.freschesolutions.custordmng.mapper.customer.CustomerDtoMapper;
import com.freschesolutions.custordmng.mapper.customer.CustomerEntityMapper;
import com.freschesolutions.custordmng.repository.CusgrpRepository;
import com.freschesolutions.custordmng.repository.CustsRepository;
import com.freschesolutions.custordmng.repository.DistsRepository;
import com.freschesolutions.custordmng.repository.SlmenRepository;

@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    // Original program name
    private static final String PROGRAM_NAME = "WWCUSTS";

    // CL Program call - XBCCLMSG - not_applicable_placeholder: XBCCLMSG service exists but exposes no callable method;
    // superseded by stateless REST architecture (no session message queue exists).
    // Clears the program message queue after every screen interaction in the legacy program.
    // In the modernized REST architecture this is not applicable — no session message queue exists.

    // CL Program call - RTNMSGTEXT - not_applicable_placeholder: RTNMSGTEXT service exists but exposes no callable
    // method; superseded by inline error messages returned via CustomerValidationResultDto.businessErrorMessage.
    // Looks up display text for a given 7-character message ID (e.g. OEM0002, Y2U0003).
    // In the modernized REST architecture, validation error messages are inline in the service
    // and returned via CustomerValidationResultDto.businessErrorMessage.

    private final CustsRepository custsRepository;
    private final CusgrpRepository cusgrpRepository;
    private final SlmenRepository slmenRepository;
    private final DistsRepository distsRepository;
    private final CustomerDtoMapper customerDtoMapper;
    private final CustomerEntityMapper customerEntityMapper;

    public CustomerServiceImpl(
            CustsRepository custsRepository,
            CusgrpRepository cusgrpRepository,
            SlmenRepository slmenRepository,
            DistsRepository distsRepository,
            CustomerDtoMapper customerDtoMapper,
            CustomerEntityMapper customerEntityMapper) {
        this.custsRepository = custsRepository;
        this.cusgrpRepository = cusgrpRepository;
        this.slmenRepository = slmenRepository;
        this.distsRepository = distsRepository;
        this.customerDtoMapper = customerDtoMapper;
        this.customerEntityMapper = customerEntityMapper;
    }

    /**
     * List customers with pagination and optional search filter.
     * Legacy origin: EXSR SFLWRT
     */
    @Override
    public CustomerPagedListDto listCustomers(Integer page, Integer size, String sort, String searchFilter) {
        PageRequest pageable;
        if (sort == null || sort.isBlank()) {
            pageable = PageRequest.of(page, size);
        } else {
            String[] parts = sort.split(",", 2);
            String propertyName = parts[0];
            Sort.Direction direction = Sort.Direction.ASC;
            if (parts.length > 1 && parts[1].equalsIgnoreCase("desc")) {
                direction = Sort.Direction.DESC;
            }
            // Validate property name against known CustsEntity attribute names
            if (!isValidSortProperty(propertyName)) {
                throw new BusinessRuleException("Invalid sort field: " + propertyName);
            }
            pageable = PageRequest.of(page, size, Sort.by(direction, propertyName));
        }

        Page<CustsEntity> resultPage = custsRepository.findByCustomerCodeStartingWith(searchFilter, pageable);

        List<CustomerListItemDto> items = resultPage.getContent().stream()
                .map(customerDtoMapper::toListItemDto)
                .collect(Collectors.toList());

        CustomerPagedListDto dto = new CustomerPagedListDto();
        dto.setItems(items);
        dto.setTotalElements(resultPage.getTotalElements());
        dto.setTotalPages(resultPage.getTotalPages());
        dto.setPage(page);
        dto.setSize(size);

        return dto;
    }

    /**
     * Retrieve a single customer record by customer code.
     * Legacy origin: EXSR GETREC
     */
    @Override
    public CustomerDto getCustomer(String customerCode) {
        CustsEntity entity = custsRepository
                .findById(customerCode)
                .orElseThrow(() -> new BusinessRuleException("Customer not found: " + customerCode));

        CusgrpEntity cusgrp =
                cusgrpRepository.findById(entity.getCustomerGroupCode()).orElse(null);
        SlmenEntity slmen = slmenRepository.findById(entity.getRepCode()).orElse(null);
        DistsEntity dists =
                distsRepository.findById(entity.getDistributorCode()).orElse(null);

        return customerDtoMapper.toDto(entity, cusgrp, slmen, dists);
    }

    /**
     * Create a new customer record.
     * Legacy origin: EXSR ADDREC → EXSR VALID1 → WRITE CUSTSR
     */
    @Override
    public CustomerDto createCustomer(CustomerCreateRequestDto customerCreateRequestDto) {
        CustomerValidationResultDto validationResult = validateForCreate(customerCreateRequestDto);
        if (!Boolean.TRUE.equals(validationResult.getValid())) {
            throw new BusinessRuleException(validationResult.getBusinessErrorMessage());
        }

        CustsEntity entity = customerEntityMapper.toNewEntity(customerCreateRequestDto);
        custsRepository.save(entity);

        return getCustomer(entity.getCustomerCode());
    }

    /**
     * Update an existing customer record.
     * Legacy origin: EXSR CHGREC → EXSR VALID1 → UPDATE CUSTSR
     */
    @Override
    public CustomerDto updateCustomer(String customerCode, CustomerUpdateRequestDto customerUpdateRequestDto) {
        CustsEntity entity = custsRepository
                .findById(customerCode)
                .orElseThrow(() -> new BusinessRuleException("Customer not found: " + customerCode));

        CustomerValidationResultDto validationResult = validateForChange(customerCode, customerUpdateRequestDto);
        if (!Boolean.TRUE.equals(validationResult.getValid())) {
            throw new BusinessRuleException(validationResult.getBusinessErrorMessage());
        }

        customerEntityMapper.applyUpdateToEntity(customerUpdateRequestDto, entity);
        custsRepository.save(entity);

        return getCustomer(customerCode);
    }

    /**
     * Delete a customer record.
     * Legacy origin: EXSR DELREC → DELETE CUSTSR
     */
    @Override
    public void deleteCustomer(String customerCode) {
        CustsEntity entity = custsRepository
                .findById(customerCode)
                .orElseThrow(() -> new BusinessRuleException("Customer not found: " + customerCode));

        custsRepository.delete(entity);
    }

    /**
     * Validate customer data before confirming a new customer addition.
     * Legacy origin: EXSR VALID1 when ACTDSP = 'ADDITION'
     */
    @Override
    public CustomerValidationResultDto validateCustomerCreate(CustomerCreateRequestDto customerCreateRequestDto) {
        return validateForCreate(customerCreateRequestDto);
    }

    /**
     * Validate customer data before confirming a change.
     * Legacy origin: EXSR VALID1 when ACTDSP = '  UPDATE'
     */
    @Override
    public CustomerValidationResultDto validateCustomerChange(
            String customerCode, CustomerUpdateRequestDto customerUpdateRequestDto) {
        return validateForChange(customerCode, customerUpdateRequestDto);
    }

    /**
     * Private validation logic for add mode. First failing rule returns immediately (mirrors legacy LEAVE).
     * Always returns a result DTO — never throws BusinessRuleException.
     */
    private CustomerValidationResultDto validateForCreate(CustomerCreateRequestDto dto) {
        // Rule 1: Customer code blank
        if (dto.getCustomerCode() == null || dto.getCustomerCode().isBlank()) {
            return buildFailureResult("OEM0002", "customerCode", "Customer code must not be blank");
        }

        // Rule 2: Duplicate customer code
        if (custsRepository.existsById(dto.getCustomerCode())) {
            return buildFailureResult(
                    "Y2U0003", "customerCode", "Customer code already exists: " + dto.getCustomerCode());
        }

        // Rule 3: Customer name blank
        if (dto.getName() == null || dto.getName().isBlank()) {
            return buildFailureResult("OEM0012", "name", "Customer name must not be blank");
        }

        // Rule 4: Customer group must exist (always validated — blank key fails CHAIN in legacy VALID1)
        String customerGroupCode = dto.getCustomerGroupCode() == null ? "" : dto.getCustomerGroupCode();
        if (!cusgrpRepository.existsById(customerGroupCode)) {
            return buildFailureResult("OES0374", "customerGroupCode", "Customer group not found: " + customerGroupCode);
        }

        // Rule 5: Salesperson must exist (always validated — blank key fails CHAIN in legacy VALID1)
        String repCode = dto.getRepCode() == null ? "" : dto.getRepCode();
        if (!slmenRepository.existsById(repCode)) {
            return buildFailureResult("OEM0023", "repCode", "Salesperson not found: " + repCode);
        }

        // Rule 6: Distributor must exist (always validated — blank key fails CHAIN in legacy VALID1)
        String distributorCode = dto.getDistributorCode() == null ? "" : dto.getDistributorCode();
        if (!distsRepository.existsById(distributorCode)) {
            return buildFailureResult("OEM0018", "distributorCode", "Distributor not found: " + distributorCode);
        }

        return buildSuccessResult();
    }

    /**
     * Private validation logic for change mode. No duplicate-key check (key cannot change in update mode).
     * First failing rule returns immediately. Always returns a result DTO — never throws BusinessRuleException.
     */
    private CustomerValidationResultDto validateForChange(String customerCode, CustomerUpdateRequestDto dto) {
        // Rule 1: Customer name blank
        if (dto.getName() == null || dto.getName().isBlank()) {
            return buildFailureResult("OEM0012", "name", "Customer name must not be blank");
        }

        // Rule 2: Customer group must exist (always validated — blank key fails CHAIN in legacy VALID1)
        String customerGroupCode = dto.getCustomerGroupCode() == null ? "" : dto.getCustomerGroupCode();
        if (!cusgrpRepository.existsById(customerGroupCode)) {
            return buildFailureResult("OES0374", "customerGroupCode", "Customer group not found: " + customerGroupCode);
        }

        // Rule 3: Salesperson must exist (always validated — blank key fails CHAIN in legacy VALID1)
        String repCode = dto.getRepCode() == null ? "" : dto.getRepCode();
        if (!slmenRepository.existsById(repCode)) {
            return buildFailureResult("OEM0023", "repCode", "Salesperson not found: " + repCode);
        }

        // Rule 4: Distributor must exist (always validated — blank key fails CHAIN in legacy VALID1)
        String distributorCode = dto.getDistributorCode() == null ? "" : dto.getDistributorCode();
        if (!distsRepository.existsById(distributorCode)) {
            return buildFailureResult("OEM0018", "distributorCode", "Distributor not found: " + distributorCode);
        }

        return buildSuccessResult();
    }

    private CustomerValidationResultDto buildSuccessResult() {
        CustomerValidationResultDto result = new CustomerValidationResultDto();
        result.setValid(true);
        return result;
    }

    private CustomerValidationResultDto buildFailureResult(String errorCode, String errorField, String errorMessage) {
        CustomerValidationResultDto result = new CustomerValidationResultDto();
        result.setValid(false);
        result.setBusinessErrorCode(errorCode);
        result.setErrorField(errorField);
        result.setBusinessErrorMessage(errorMessage);
        return result;
    }

    private boolean isValidSortProperty(String propertyName) {
        return switch (propertyName) {
            case "customerCode",
                    "name",
                    "creditLimit",
                    "lastSaleDate",
                    "statementAccountCode",
                    "relatedAccountCode",
                    "taxRegistration",
                    "bankNumber",
                    "bankAccountNumber",
                    "forexCode",
                    "customerGroupCode",
                    "repCode",
                    "distributorCode",
                    "termsCode",
                    "settlementDiscountCode",
                    "interestCode",
                    "creditGuarantee",
                    "backOrderStatus",
                    "languageCode",
                    "dateLoaded",
                    "modifiedDate" -> true;
            default -> false;
        };
    }

    /**
     * TODO: Stub for program CALENDAR. Parameters: dateField (LocalDate in/out), screenLine (int), screenColumn (int).
     * The CALENDAR popup date-picker program is invoked when the user clicks Prompt on a date field.
     * In the modernized architecture this is handled entirely by the frontend; this stub is a placeholder only.
     */
    private LocalDate callCalendar(LocalDate dateField, int screenLine, int screenColumn) {
        // Program call - CALENDAR - not_applicable_placeholder: superseded by frontend date input handling; the
        // CALENDAR popup date-picker is a green-screen UI interaction with no meaning in the stateless REST
        // architecture.
        // The CALENDAR popup is now handled entirely by the frontend date picker component.
        return dateField;
    }
}
