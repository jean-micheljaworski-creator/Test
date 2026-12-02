package com.freschesolutions.custordmng.service.contractorder;

// CL Program call - XBCCLMSG - not_applicable_placeholder: XBCCLMSG CL service exists but exposes no callable method;
// superseded by stateless REST model (clearing a message subfile after screen display has no meaning in a stateless
// request/response model)
// Purpose: Clears the program's message queue after every screen display. No equivalent needed in stateless REST.

// CL Program call - RTNMSGTEXT - not_applicable_placeholder: RTNMSGTEXT CL service exists but exposes no callable
// method; superseded by inline Java string composition of error messages
// Purpose: Retrieves formatted message text from an IBM i message file given a MSGID. In this service,
//          error messages are composed inline as Java strings. Error codes are preserved in exception messages
//          and in ContractOrderValidateResultDto.businessErrorCode.

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.freschesolutions.custordmng.dto.contractorder.ContractOrderCreateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderListItemDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderPagedListDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderUpdateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderValidateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderValidateResultDto;
import com.freschesolutions.custordmng.entity.ConhdrEntity;
import com.freschesolutions.custordmng.entity.Conhdrl1Entity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.OrdstsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;
import com.freschesolutions.custordmng.exception.business.BusinessRuleException;
import com.freschesolutions.custordmng.mapper.contractorder.ContractOrderDtoMapper;
import com.freschesolutions.custordmng.repository.ConhdrRepository;
import com.freschesolutions.custordmng.repository.Conhdrl1Repository;
import com.freschesolutions.custordmng.repository.CustsRepository;
import com.freschesolutions.custordmng.repository.OrdstsRepository;
import com.freschesolutions.custordmng.repository.SlmenRepository;

@Service
@Transactional
public class ContractOrderServiceImpl implements ContractOrderService {

    // Original program name
    private static final String PROGRAM_NAME = "WWCONHDR";

    private static final Logger log = LoggerFactory.getLogger(ContractOrderServiceImpl.class);

    private final ConhdrRepository conhdrRepository;
    private final Conhdrl1Repository conhdrl1Repository;
    private final CustsRepository custsRepository;
    private final SlmenRepository slmenRepository;
    private final OrdstsRepository ordstsRepository;
    private final ContractOrderDtoMapper contractOrderDtoMapper;

    public ContractOrderServiceImpl(
            ConhdrRepository conhdrRepository,
            Conhdrl1Repository conhdrl1Repository,
            CustsRepository custsRepository,
            SlmenRepository slmenRepository,
            OrdstsRepository ordstsRepository,
            ContractOrderDtoMapper contractOrderDtoMapper) {
        this.conhdrRepository = conhdrRepository;
        this.conhdrl1Repository = conhdrl1Repository;
        this.custsRepository = custsRepository;
        this.slmenRepository = slmenRepository;
        this.ordstsRepository = ordstsRepository;
        this.contractOrderDtoMapper = contractOrderDtoMapper;
    }

    /**
     * List contract order headers for a customer with pagination and optional search.
     * Mirrors the legacy SFLWRT / LOCATE function on CONHDRL1.
     */
    @Override
    public ContractOrderPagedListDto listContractOrders(
            String debtorCode, Integer page, Integer size, String sort, Integer contractNumberSearch) {

        int effectivePage = page != null ? page : 0;
        int effectiveSize = size != null ? size : 20;

        Sort fixedSort = Sort.by(Sort.Order.asc("debtorCode"), Sort.Order.asc("contractNumber"));
        Pageable pageable = PageRequest.of(effectivePage, effectiveSize, fixedSort);

        Page<Conhdrl1Entity> entityPage;
        if (contractNumberSearch == null) {
            entityPage = conhdrl1Repository.findByDebtorCode(debtorCode, pageable);
        } else {
            entityPage = conhdrl1Repository.findByDebtorCodeAndContractNumberFrom(
                    debtorCode, contractNumberSearch, pageable);
        }

        // Resolve customer name once for list header and rows
        Optional<CustsEntity> custs = custsRepository.findById(debtorCode);

        // Batch-resolve status descriptions — one query for all distinct status codes
        Set<String> statusCodes =
                entityPage.getContent().stream().map(Conhdrl1Entity::getStatus).collect(Collectors.toSet());
        Map<String, OrdstsEntity> statusMap = ordstsRepository.findAllById(statusCodes).stream()
                .collect(Collectors.toMap(OrdstsEntity::getStatusCode, e -> e));

        List<ContractOrderListItemDto> items = entityPage.getContent().stream()
                .map(entity -> {
                    OrdstsEntity ordsts = statusMap.get(entity.getStatus());
                    return contractOrderDtoMapper.toListItemDto(entity, ordsts, custs.orElse(null));
                })
                .collect(Collectors.toList());

        // Build customerRepresentativeName header field (SNAME from original program)
        String customerRepresentativeName = null;
        if (custs.isPresent()) {
            String repCode = custs.get().getRepCode();
            if (repCode != null && !repCode.isBlank()) {
                Optional<SlmenEntity> slmen = slmenRepository.findById(repCode);
                if (slmen.isPresent()) {
                    customerRepresentativeName = slmen.get().getFullName();
                }
            }
        }

        ContractOrderPagedListDto result = new ContractOrderPagedListDto();
        result.setItems(items);
        result.setTotalElements(entityPage.getTotalElements());
        result.setTotalPages(entityPage.getTotalPages());
        result.setPage(entityPage.getNumber());
        result.setSize(entityPage.getSize());
        result.setCustomerRepresentativeName(customerRepresentativeName);
        return result;
    }

    /**
     * Get a single contract order header by contract number.
     * Mirrors the legacy DSPREC subroutine.
     */
    @Override
    public ContractOrderDto getContractOrder(Integer contractNumber) {
        Optional<ConhdrEntity> opt = conhdrRepository.findById(contractNumber);
        if (opt.isEmpty()) {
            throw new BusinessRuleException("Contract order not found: " + contractNumber);
        }
        ConhdrEntity entity = opt.get();

        Optional<OrdstsEntity> ordsts = ordstsRepository.findById(entity.getStatus());
        Optional<SlmenEntity> slmen = slmenRepository.findById(entity.getRepCode());
        Optional<CustsEntity> custs = custsRepository.findById(entity.getDebtorCode());

        return contractOrderDtoMapper.toDto(entity, ordsts.orElse(null), slmen.orElse(null), custs.orElse(null));
    }

    /**
     * Create a new contract order header.
     * Mirrors the legacy ADDREC + VALIDT (for add) subroutines.
     */
    @Override
    public ContractOrderDto createContractOrder(ContractOrderCreateRequestDto contractOrderCreateRequestDto) {
        ContractOrderCreateRequestDto request = contractOrderCreateRequestDto;

        // Validate — duplicate contract number (Y2U0003)
        if (conhdrRepository.existsByContractNumber(request.getContractNumber())) {
            throw new BusinessRuleException("Contract order number already exists: " + request.getContractNumber());
        }

        // Validate — customer exists (OEM0002)
        Optional<CustsEntity> custs = custsRepository.findById(request.getDebtorCode());
        if (custs.isEmpty()) {
            throw new BusinessRuleException("Customer not found: " + request.getDebtorCode());
        }

        // Validate — status exists (OEM0019)
        Optional<OrdstsEntity> ordsts = ordstsRepository.findById(request.getStatus());
        if (ordsts.isEmpty()) {
            throw new BusinessRuleException("Status code not found: " + request.getStatus());
        }

        // Validate — rep exists (OEM0023)
        Optional<SlmenEntity> slmen = slmenRepository.findById(request.getRepCode());
        if (slmen.isEmpty()) {
            throw new BusinessRuleException("Representative code not found: " + request.getRepCode());
        }

        // Program call - XBCCLMSG - not_applicable_placeholder: XBCCLMSG CL service exists but exposes no callable
        // method; superseded by stateless REST model (clearing a message subfile after screen display has no meaning in
        // a stateless request/response model)
        // Program call - RTNMSGTEXT - not_applicable_placeholder: RTNMSGTEXT CL service exists but exposes no callable
        // method; superseded by inline Java string composition of error messages

        ConhdrEntity entity = contractOrderDtoMapper.toEntity(request);
        ConhdrEntity saved = conhdrRepository.save(entity);

        return contractOrderDtoMapper.toDto(saved, ordsts.orElse(null), slmen.orElse(null), custs.orElse(null));
    }

    /**
     * Update an existing contract order header.
     * Mirrors the legacy CHGREC + SAVEDATA/RESTOREDATA + re-chain under lock subroutines.
     */
    @Override
    public ContractOrderDto updateContractOrder(
            Integer contractNumber, ContractOrderUpdateRequestDto contractOrderUpdateRequestDto) {
        ContractOrderUpdateRequestDto request = contractOrderUpdateRequestDto;

        // Validate — customer exists (OEM0002)
        Optional<CustsEntity> custs = custsRepository.findById(request.getDebtorCode());
        if (custs.isEmpty()) {
            throw new BusinessRuleException("Customer not found: " + request.getDebtorCode());
        }

        // Validate — status exists (OEM0019)
        Optional<OrdstsEntity> ordsts = ordstsRepository.findById(request.getStatus());
        if (ordsts.isEmpty()) {
            throw new BusinessRuleException("Status code not found: " + request.getStatus());
        }

        // Validate — rep exists (OEM0023)
        Optional<SlmenEntity> slmen = slmenRepository.findById(request.getRepCode());
        if (slmen.isEmpty()) {
            throw new BusinessRuleException("Representative code not found: " + request.getRepCode());
        }

        // Load record under pessimistic write lock (mirrors re-chain under lock in CHGREC before UPDATE)
        Optional<ConhdrEntity> opt;
        try {
            opt = conhdrRepository.findByContractNumberForUpdate(contractNumber);
        } catch (jakarta.persistence.PessimisticLockException | jakarta.persistence.LockTimeoutException e) {
            throw new BusinessRuleException("Contract order is locked by another user: " + contractNumber, e);
        }

        if (opt.isEmpty()) {
            throw new BusinessRuleException("Contract order not found: " + contractNumber);
        }
        ConhdrEntity entity = opt.get();

        // Apply updates (mirrors RESTOREDATA writing preserved edits back over re-read record)
        contractOrderDtoMapper.applyUpdate(request, entity);

        ConhdrEntity saved = conhdrRepository.save(entity);

        return contractOrderDtoMapper.toDto(saved, ordsts.orElse(null), slmen.orElse(null), custs.orElse(null));
    }

    /**
     * Delete a contract order header.
     * Mirrors the legacy DELREC + re-chain under lock + DELETE CONHDRR subroutines.
     */
    @Override
    public void deleteContractOrder(Integer contractNumber) {
        // Load record under pessimistic write lock (mirrors re-chain under lock in DELREC)
        Optional<ConhdrEntity> opt;
        try {
            opt = conhdrRepository.findByContractNumberForUpdate(contractNumber);
        } catch (jakarta.persistence.PessimisticLockException | jakarta.persistence.LockTimeoutException e) {
            throw new BusinessRuleException("Contract order is locked by another user: " + contractNumber, e);
        }

        if (opt.isEmpty()) {
            throw new BusinessRuleException("Contract order not found: " + contractNumber);
        }
        ConhdrEntity entity = opt.get();

        // Delete the record; JPA exceptions propagate as technical errors (HTTP 500)
        conhdrRepository.delete(entity);
    }

    /**
     * Validate contract order header fields before confirming an add or change.
     * Mirrors the legacy VALIDT subroutine (pre-confirmation check).
     * Always returns HTTP 200 with a structured result — never throws BusinessRuleException.
     */
    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ContractOrderValidateResultDto validateContractOrder(
            Integer contractNumber, ContractOrderValidateRequestDto contractOrderValidateRequestDto) {
        ContractOrderValidateRequestDto request = contractOrderValidateRequestDto;

        // 1. Duplicate check (add mode only) — Y2U0003
        if (Boolean.TRUE.equals(request.getIsAddMode())) {
            if (conhdrRepository.existsByContractNumber(request.getContractNumber())) {
                return buildValidateResult(
                        "Y2U0003", "Contract order number already exists: " + request.getContractNumber());
            }
        }

        // 2. Customer must exist — OEM0002
        if (custsRepository.findById(request.getDebtorCode()).isEmpty()) {
            return buildValidateResult("OEM0002", "Customer not found: " + request.getDebtorCode());
        }

        // 3. Status must exist — OEM0019
        if (ordstsRepository.findById(request.getStatus()).isEmpty()) {
            return buildValidateResult("OEM0019", "Status code not found: " + request.getStatus());
        }

        // 4. Rep must exist — OEM0023
        if (slmenRepository.findById(request.getRepCode()).isEmpty()) {
            return buildValidateResult("OEM0023", "Representative code not found: " + request.getRepCode());
        }

        // All passed
        return buildSuccessResult();
    }

    // -------------------------------------------------------------------------
    // Private helper methods
    // -------------------------------------------------------------------------

    private ContractOrderValidateResultDto buildValidateResult(String errorCode, String errorMessage) {
        ContractOrderValidateResultDto result = new ContractOrderValidateResultDto();
        result.setValid(false);
        result.setBusinessErrorCode(errorCode);
        result.setBusinessErrorMessage(errorMessage);
        return result;
    }

    private ContractOrderValidateResultDto buildSuccessResult() {
        ContractOrderValidateResultDto result = new ContractOrderValidateResultDto();
        result.setValid(true);
        return result;
    }

    /**
     * Stub for WWCONDET — Work with Order Details.
     * Called from the Lines action (option 7 on subfile row, or Lines button from entry screen).
     * Parameters: contractNumber (Integer, in), debtorCode (String, in), customerName (String, in/out).
     */
    private void callWwcondet(Integer contractNumber, String debtorCode, String customerName) {
        // Program call - WWCONDET - multi_program_placeholder
        // TODO: Implement call to WWCONDET with parameters: contractNumber, debtorCode, customerName
    }

    /**
     * Stub for CUSTSSEL — Customer selection/lookup window.
     * Called from the Prompt action when cursor is on the customer number field (XWBCCD).
     * Parameters: debtorCode (String, in/out), customerName (String, in/out).
     */
    private String[] callCustssel(String debtorCode, String customerName) {
        // Program call - CUSTSSEL - multi_program_placeholder
        // TODO: Implement call to CUSTSSEL with parameters: debtorCode, customerName
        return new String[] {debtorCode, customerName};
    }

    /**
     * Stub for ORDSTSEL — Status-code selection/lookup window.
     * Called from the Prompt action when cursor is on the status field (XWSTAT).
     * Parameters: statusCode (String, in/out), statusDescription (String, in/out).
     */
    private String[] callOrdstsel(String statusCode, String statusDescription) {
        // Program call - ORDSTSEL - multi_program_placeholder
        // TODO: Implement call to ORDSTSEL with parameters: statusCode, statusDescription
        return new String[] {statusCode, statusDescription};
    }

    /**
     * Stub for SLMENSEL — Representative selection/lookup window.
     * Called from the Prompt action (SRPROM) when cursor is on the representative field (PERSON/XWPERN).
     * Parameters: repCode (String, in/out), repName (String, in/out).
     */
    private String[] callSlmensel(String repCode, String repName) {
        // Program call - SLMENSEL - not_applicable_placeholder: SLMENSEL is interactive; the call is handled as
        // frontend navigation
        return new String[] {repCode, repName};
    }
}
