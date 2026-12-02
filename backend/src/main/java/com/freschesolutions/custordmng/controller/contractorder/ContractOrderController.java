package com.freschesolutions.custordmng.controller.contractorder;

import com.freschesolutions.custordmng.dto.contractorder.ContractOrderCreateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderPagedListDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderUpdateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderValidateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderValidateResultDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.custordmng.service.contractorder.ContractOrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
@RestController
@RequestMapping("/api/v1/contractorder")
@Tag(name = "contractOrder", description = "Contract order header maintenance and inquiry operations")
public class ContractOrderController {

    private final ContractOrderService service;

    public ContractOrderController(ContractOrderService service) {
        this.service = service;
    }

    /**
     * POST /contract-orders : Add a new contract order header for a customer (legacy Add mode)
     */
    @Operation(operationId = "createContractOrder", summary = "Add a new contract order header for a customer (legacy Add mode)", description = "Creates a new contract header record. The contract number must be non-zero and must not already exist. The customer number, status code, and representative code are all validated against their respective reference files before the record is written.")
    @PostMapping("/contract-orders")
    @ResponseStatus(HttpStatus.OK)
    public ContractOrderDto createContractOrder(
            @Valid @RequestBody ContractOrderCreateRequestDto contractOrderCreateRequestDto) {
        return service.createContractOrder(contractOrderCreateRequestDto);
    }

    /**
     * DELETE /contract-orders/{contractNumber} : Delete a contract order header (legacy Delete mode)
     */
    @Operation(operationId = "deleteContractOrder", summary = "Delete a contract order header (legacy Delete mode)", description = "Physically removes the contract header record identified by the contract number. The backend re-reads the record under lock immediately before deletion; if the record is not found or is locked by another job, a 422 business error is returned (OES0115 / Y3U9999 / OEM0004).")
    @DeleteMapping("/contract-orders/{contractNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteContractOrder(
            @Min(value = 1) @Max(value = 999999) @PathVariable("contractNumber") Integer contractNumber) {
        service.deleteContractOrder(contractNumber);
    }

    /**
     * GET /contract-orders/{contractNumber} : Get a single contract order header by contract number (legacy Display mode)
     */
    @Operation(operationId = "getContractOrder", summary = "Get a single contract order header by contract number (legacy Display mode)", description = "Retrieves a contract header record by its contract number. Returns 422 if the record is not found (OES0115), locked by another job (Y3U9999), or otherwise unavailable (OEM0004).")
    @GetMapping("/contract-orders/{contractNumber}")
    @ResponseStatus(HttpStatus.OK)
    public ContractOrderDto getContractOrder(
            @Min(value = 1) @Max(value = 999999) @PathVariable("contractNumber") Integer contractNumber) {
        return service.getContractOrder(contractNumber);
    }

    /**
     * GET /contract-orders : List contract order headers for a customer with pagination and optional search (legacy Work with Orders list function)
     */
    @Operation(operationId = "listContractOrders", summary = "List contract order headers for a customer with pagination and optional search (legacy Work with Orders list function)", description = "Returns a paginated list of contract header records for the specified customer. When contractNumberSearch is provided, results are filtered to records whose contract number exactly matches or is prefixed by the entered value, with the exact match appearing first.")
    @GetMapping("/contract-orders")
    @ResponseStatus(HttpStatus.OK)
    public ContractOrderPagedListDto listContractOrders(
            @NotNull @Size(min = 1, max = 11) @RequestParam(value = "debtorCode", required = true) String debtorCode,
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Min(value = 1) @RequestParam(value = "contractNumberSearch", required = false) Integer contractNumberSearch) {
        return service.listContractOrders(debtorCode, page, size, sort, contractNumberSearch);
    }

    /**
     * PUT /contract-orders/{contractNumber} : Change an existing contract order header (legacy Change/Edit mode)
     */
    @Operation(operationId = "updateContractOrder", summary = "Change an existing contract order header (legacy Change/Edit mode)", description = "Updates an existing contract header record identified by its contract number. The customer number, status code, and representative code are validated before the update is applied. To support optimistic concurrency, the backend re-reads the record under lock immediately before applying the update; if the record has been deleted or locked by another job between the initial load and the confirmed save, a 422 business error is returned. The request body must not include the contract number — it is supplied as the path parameter.")
    @PutMapping("/contract-orders/{contractNumber}")
    @ResponseStatus(HttpStatus.OK)
    public ContractOrderDto updateContractOrder(
            @Min(value = 1) @Max(value = 999999) @PathVariable("contractNumber") Integer contractNumber,
            @Valid @RequestBody ContractOrderUpdateRequestDto contractOrderUpdateRequestDto) {
        return service.updateContractOrder(contractNumber, contractOrderUpdateRequestDto);
    }

    /**
     * POST /contract-orders/{contractNumber}/actions/validate : Validate contract order header fields before confirming an add or change (legacy VALIDT pre-confirmation validation)
     */
    @Operation(operationId = "validateContractOrder", summary = "Validate contract order header fields before confirming an add or change (legacy VALIDT pre-confirmation validation)", description = "Performs the same field-level validation checks as the add and change operations — contract number non-zero, uniqueness on add, customer existence, status code existence, and representative code existence — and returns a structured result indicating success or the first business error encountered. Always returns HTTP 200; the frontend discriminates on the response structure. Pass isAddMode true when validating a new contract (triggers the duplicate-contract-number check).")
    @PostMapping("/contract-orders/{contractNumber}/actions/validate")
    @ResponseStatus(HttpStatus.OK)
    public ContractOrderValidateResultDto validateContractOrder(
            @Min(value = 1) @Max(value = 999999) @PathVariable("contractNumber") Integer contractNumber,
            @Valid @RequestBody ContractOrderValidateRequestDto contractOrderValidateRequestDto) {
        return service.validateContractOrder(contractNumber, contractOrderValidateRequestDto);
    }
}
