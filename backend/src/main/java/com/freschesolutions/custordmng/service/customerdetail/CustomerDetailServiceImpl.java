package com.freschesolutions.custordmng.service.customerdetail;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailBalanceSalesValidateRequestDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailBalanceSalesValidateResultDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailCustomerGroupDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailCustomerGroupPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDistributorDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDistributorPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailIdentificationValidateRequestDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailIdentificationValidateResultDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailProspectCustomerDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailProspectCustomerPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailSalespersonDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailSalespersonPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailUpdateRequestDto;
import com.freschesolutions.custordmng.entity.Cusfl3Entity;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;
import com.freschesolutions.custordmng.mapper.customerdetail.CustomerDetailMapper;
import com.freschesolutions.custordmng.mapper.customerdetail.CustomerDetailReferenceMapper;
import com.freschesolutions.custordmng.repository.Cusfl3Repository;
import com.freschesolutions.custordmng.repository.CusgrpRepository;
import com.freschesolutions.custordmng.repository.CustsRepository;
import com.freschesolutions.custordmng.repository.DistsRepository;
import com.freschesolutions.custordmng.repository.SlmenRepository;

@Service
@Transactional
public class CustomerDetailServiceImpl implements CustomerDetailService {

    private static final Logger log = LoggerFactory.getLogger(CustomerDetailServiceImpl.class);
    // Original program name
    private static final String PROGRAM_NAME = "CUSTMNT1";

    private final CustsRepository custsRepository;
    private final CusgrpRepository cusgrpRepository;
    private final SlmenRepository slmenRepository;
    private final DistsRepository distsRepository;
    private final Cusfl3Repository cusfl3Repository;
    private final CustomerDetailMapper customerDetailMapper;
    private final CustomerDetailReferenceMapper customerDetailReferenceMapper;

    public CustomerDetailServiceImpl(
            CustsRepository custsRepository,
            CusgrpRepository cusgrpRepository,
            SlmenRepository slmenRepository,
            DistsRepository distsRepository,
            Cusfl3Repository cusfl3Repository,
            CustomerDetailMapper customerDetailMapper,
            CustomerDetailReferenceMapper customerDetailReferenceMapper) {
        this.custsRepository = custsRepository;
        this.cusgrpRepository = cusgrpRepository;
        this.slmenRepository = slmenRepository;
        this.distsRepository = distsRepository;
        this.cusfl3Repository = cusfl3Repository;
        this.customerDetailMapper = customerDetailMapper;
        this.customerDetailReferenceMapper = customerDetailReferenceMapper;
    }

    @Override
    public CustomerDetailDto getCustomer(String customerCode) {
        CustsEntity entity = custsRepository
                .findById(customerCode)
                .orElseThrow(() -> new CustomerDetailException("Customer not found: " + customerCode));

        String customerGroupDescription = resolveCustomerGroupDescription(entity.getCustomerGroupCode());
        String salespersonName = resolveSalespersonName(entity.getRepCode());
        String distributorName = resolveDistributorName(entity.getDistributorCode());

        return customerDetailMapper.toDto(entity, customerGroupDescription, salespersonName, distributorName);
    }

    @Override
    public CustomerDetailDto updateCustomer(String customerCode, CustomerDetailUpdateRequestDto dto) {
        // Validate: customer group existence (only if non-blank)
        if (dto.getCustomerGroupCode() != null && !dto.getCustomerGroupCode().isBlank()) {
            cusgrpRepository
                    .findById(dto.getCustomerGroupCode())
                    .orElseThrow(() ->
                            new CustomerDetailException("Customer group not found: " + dto.getCustomerGroupCode()));
        }

        // Validate: salesperson existence
        slmenRepository
                .findById(dto.getRepCode())
                .orElseThrow(() -> new CustomerDetailException("Salesperson not found: " + dto.getRepCode()));

        // Validate: distributor existence
        distsRepository
                .findById(dto.getDistributorCode())
                .orElseThrow(() -> new CustomerDetailException("Distributor not found: " + dto.getDistributorCode()));

        // Validate: balance vs credit limit
        if (dto.getCreditLimit() != null && dto.getBalance() != null) {
            BigDecimal creditLimit = BigDecimal.valueOf(dto.getCreditLimit());
            BigDecimal balance = BigDecimal.valueOf(dto.getBalance());
            if (creditLimit.subtract(balance).compareTo(BigDecimal.ZERO) < 0) {
                throw new CustomerDetailException("Balance exceeds credit limit");
            }
        }

        // Validate: prospect/customer existence
        cusfl3Repository
                .findById(dto.getProspectNumber())
                .orElseThrow(() ->
                        new CustomerDetailException("Prospect/customer number not found: " + dto.getProspectNumber()));

        // Load existing record — update-only, never create
        CustsEntity entity = custsRepository
                .findById(customerCode)
                .orElseThrow(() -> new CustomerDetailException("Customer not found: " + customerCode));

        // Apply changes and persist
        customerDetailMapper.applyUpdateToEntity(dto, entity);
        custsRepository.save(entity);

        // Resolve descriptions for the response DTO
        String customerGroupDescription = resolveCustomerGroupDescription(entity.getCustomerGroupCode());
        String salespersonName = resolveSalespersonName(entity.getRepCode());
        String distributorName = resolveDistributorName(entity.getDistributorCode());

        return customerDetailMapper.toDto(entity, customerGroupDescription, salespersonName, distributorName);
    }

    @Override
    public CustomerDetailIdentificationValidateResultDto validateCustomerIdentification(
            String customerCode, CustomerDetailIdentificationValidateRequestDto dto) {

        CustomerDetailIdentificationValidateResultDto result = new CustomerDetailIdentificationValidateResultDto();

        // Customer group existence check (only if non-blank)
        if (dto.getCustomerGroupCode() != null && !dto.getCustomerGroupCode().isBlank()) {
            Optional<CusgrpEntity> groupOpt = cusgrpRepository.findById(dto.getCustomerGroupCode());
            if (groupOpt.isEmpty()) {
                result.setValid(false);
                result.setBusinessErrorCode("OES0374");
                result.setBusinessErrorMessage(resolveErrorMessage("OES0374"));
                return result;
            }
            result.setCustomerGroupDescription(groupOpt.get().getDescription());
        }

        // Salesperson existence check
        Optional<SlmenEntity> salespersonOpt = slmenRepository.findById(dto.getRepCode());
        if (salespersonOpt.isEmpty()) {
            result.setValid(false);
            result.setBusinessErrorCode("OEM0023");
            result.setBusinessErrorMessage(resolveErrorMessage("OEM0023"));
            return result;
        }
        result.setSalespersonName(salespersonOpt.get().getFullName());

        // Distributor existence check
        Optional<DistsEntity> distributorOpt = distsRepository.findById(dto.getDistributorCode());
        if (distributorOpt.isEmpty()) {
            result.setValid(false);
            result.setBusinessErrorCode("OEM0018");
            result.setBusinessErrorMessage(resolveErrorMessage("OEM0018"));
            return result;
        }
        result.setDistributorName(distributorOpt.get().getDescription());

        result.setValid(true);
        return result;
    }

    @Override
    public CustomerDetailBalanceSalesValidateResultDto validateCustomerBalanceSales(
            String customerCode, CustomerDetailBalanceSalesValidateRequestDto dto) {

        CustomerDetailBalanceSalesValidateResultDto result = new CustomerDetailBalanceSalesValidateResultDto();

        // Balance vs credit limit check
        if (dto.getCreditLimit() != null && dto.getBalance() != null) {
            BigDecimal creditLimit = BigDecimal.valueOf(dto.getCreditLimit());
            BigDecimal balance = BigDecimal.valueOf(dto.getBalance());
            if (creditLimit.subtract(balance).compareTo(BigDecimal.ZERO) < 0) {
                result.setValid(false);
                result.setBusinessErrorCode("OES0373");
                result.setBusinessErrorMessage(resolveErrorMessage("OES0373"));
                return result;
            }
        }

        // Prospect/customer existence check
        Optional<Cusfl3Entity> prospectOpt = cusfl3Repository.findById(dto.getProspectNumber());
        if (prospectOpt.isEmpty()) {
            result.setValid(false);
            result.setBusinessErrorCode("CNP0002");
            result.setBusinessErrorMessage(resolveErrorMessage("CNP0002"));
            return result;
        }

        result.setValid(true);
        return result;
    }

    @Override
    public CustomerDetailCustomerGroupPagedListDto listCustomerGroups(
            Integer page, Integer size, String sort, String searchFilter) {
        Pageable pageable = buildPageable(page, size, sort, "customerGroupCode");
        Page<CusgrpEntity> resultPage = cusgrpRepository.searchCustomerGroups(searchFilter, pageable);
        return customerDetailReferenceMapper.toCustomerGroupPagedListDto(resultPage);
    }

    @Override
    public CustomerDetailCustomerGroupDto getCustomerGroup(String customerGroupCode) {
        CusgrpEntity entity = cusgrpRepository
                .findById(customerGroupCode)
                .orElseThrow(() -> new CustomerDetailException("Customer group not found: " + customerGroupCode));
        return customerDetailReferenceMapper.toCustomerGroupDto(entity);
    }

    @Override
    public CustomerDetailSalespersonPagedListDto listSalespersons(
            Integer page, Integer size, String sort, String searchFilter) {
        Pageable pageable = buildPageable(page, size, sort, "personId");
        Page<SlmenEntity> resultPage = slmenRepository.searchSalespersons(searchFilter, pageable);
        return customerDetailReferenceMapper.toSalespersonPagedListDto(resultPage);
    }

    @Override
    public CustomerDetailSalespersonDto getSalesperson(String personId) {
        SlmenEntity entity = slmenRepository
                .findById(personId)
                .orElseThrow(() -> new CustomerDetailException("Salesperson not found: " + personId));
        return customerDetailReferenceMapper.toSalespersonDto(entity);
    }

    @Override
    public CustomerDetailDistributorPagedListDto listDistributors(
            Integer page, Integer size, String sort, String searchFilter) {
        Pageable pageable = buildPageable(page, size, sort, "distributionCode");
        Page<DistsEntity> resultPage = distsRepository.searchDistributors(searchFilter, pageable);
        return customerDetailReferenceMapper.toDistributorPagedListDto(resultPage);
    }

    @Override
    public CustomerDetailDistributorDto getDistributor(String distributionCode) {
        DistsEntity entity = distsRepository
                .findById(distributionCode)
                .orElseThrow(() -> new CustomerDetailException("Distributor not found: " + distributionCode));
        return customerDetailReferenceMapper.toDistributorDto(entity);
    }

    @Override
    public CustomerDetailProspectCustomerPagedListDto listProspectCustomers(
            Integer page, Integer size, String sort, String searchFilter) {
        Pageable pageable = buildPageable(page, size, sort, "customerNumber");
        Page<Cusfl3Entity> resultPage = cusfl3Repository.searchProspectCustomers(searchFilter, pageable);
        return customerDetailReferenceMapper.toProspectCustomerPagedListDto(resultPage);
    }

    @Override
    public CustomerDetailProspectCustomerDto getProspectCustomer(Integer customerNumber) {
        Cusfl3Entity entity = cusfl3Repository
                .findById(customerNumber)
                .orElseThrow(() -> new CustomerDetailException("Prospect/customer not found: " + customerNumber));
        return customerDetailReferenceMapper.toProspectCustomerDto(entity);
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private Pageable buildPageable(Integer page, Integer size, String sort, String defaultSortField) {
        int pageNum = (page != null) ? page : 0;
        int pageSize = (size != null) ? size : 20;
        if (sort != null && !sort.isBlank()) {
            String[] parts = sort.split(",");
            String property = parts[0].trim();
            Sort.Direction direction = (parts.length > 1 && "desc".equalsIgnoreCase(parts[1].trim()))
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;
            return PageRequest.of(pageNum, pageSize, Sort.by(direction, property));
        }
        return PageRequest.of(pageNum, pageSize, Sort.by(Sort.Direction.ASC, defaultSortField));
    }

    private String resolveCustomerGroupDescription(String groupCode) {
        if (groupCode == null || groupCode.isBlank()) {
            return null;
        }
        return cusgrpRepository
                .findById(groupCode)
                .map(CusgrpEntity::getDescription)
                .orElse(null);
    }

    private String resolveSalespersonName(String repCode) {
        if (repCode == null || repCode.isBlank()) {
            return null;
        }
        return slmenRepository.findById(repCode).map(SlmenEntity::getFullName).orElse(null);
    }

    private String resolveDistributorName(String distributorCode) {
        if (distributorCode == null || distributorCode.isBlank()) {
            return null;
        }
        return distsRepository
                .findById(distributorCode)
                .map(DistsEntity::getDescription)
                .orElse(null);
    }

    /**
     * Resolves a message ID to its display text.
     * The legacy program called RTNMSGTEXT (a CL program) for this lookup.
     * Returns a descriptive fallback message until the real integration is wired.
     *
     * // CL Program call - RTNMSGTEXT - not_applicable_placeholder: RTNMSGTEXT is generated but exposes no callable method (CL message-file features are unsupported)
     * TODO: Replace stub body with call to RTNMSGTEXT service once available.
     * Parameters: MSGID (7-char in), ERRMSG (132-char out)
     */
    private String resolveErrorMessage(String msgId) {
        // CL Program call - RTNMSGTEXT - not_applicable_placeholder: RTNMSGTEXT is generated but exposes no callable
        // method (CL message-file features are unsupported)
        // TODO: wire to RTNMSGTEXT integration when available; params: msgId (in, 7-char), returns errmsg (out,
        // 132-char)
        return "Validation error: " + msgId;
    }

    /**
     * Stub for the legacy CUSFSEL program used to let the user pick a prospect/customer number.
     * The frontend handles the selection dialog as a stateless lookup — this stub is retained
     * only as documentation of the original call site.
     *
     * // Program call - CUSFSEL - multi_program_placeholder
     * TODO: wire to CUSFSEL integration when available; params: cusprm (in/out, 5P0 numeric)
     */
    private int callCusfsel(int cusprm) {
        // Program call - CUSFSEL - multi_program_placeholder
        // TODO: params: cusprm initialized to 0 before call; returns new prospect/customer number or 0 if cancelled
        return cusprm;
    }

    /**
     * Stub for the legacy CALENDAR program used to open a date-picker popup.
     * Date input is handled by the frontend DateInput component — this stub is retained
     * only as documentation of the original call site.
     *
     * // Program call - CALENDAR - not_applicable_placeholder: superseded by the frontend DateInput component, which handles date picking client-side; no meaning in a stateless request/response model
     * TODO: wire to CALENDAR integration when available;
     *       params: dateField (in/out, date value), sline (2P0 row position), spost (2P0 column position)
     */
    private java.time.LocalDate callCalendar(java.time.LocalDate dateField, int sline, int spost) {
        // Program call - CALENDAR - not_applicable_placeholder: superseded by the frontend DateInput component, which
        // handles date picking client-side; no meaning in a stateless request/response model
        // TODO: params: dateField (in/out), sline=15 for all date fields,
        //       spost=40 for SWBPD0 (dateLoaded), spost=22 for SWBAD0/SWARDT/SWASDT/SWBQDT
        return dateField;
    }
}
