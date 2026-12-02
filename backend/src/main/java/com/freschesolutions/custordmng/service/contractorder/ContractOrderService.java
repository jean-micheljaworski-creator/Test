package com.freschesolutions.custordmng.service.contractorder;

import com.freschesolutions.custordmng.dto.contractorder.ContractOrderCreateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderPagedListDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderUpdateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderValidateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderValidateResultDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the contractOrder endpoints (/api/v1/contractorder), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated ContractOrderController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface ContractOrderService {

    /**
     * Add a new contract order header for a customer (legacy Add mode)
     * Creates a new contract header record. The contract number must be non-zero and must not already exist. The customer number, status code, and representative code are all validated against their respective reference files before the record is written.
     * @param contractOrderCreateRequestDto  (required)
     * @return The newly created contract order header
     */
    ContractOrderDto createContractOrder(ContractOrderCreateRequestDto contractOrderCreateRequestDto);

    /**
     * Delete a contract order header (legacy Delete mode)
     * Physically removes the contract header record identified by the contract number. The backend re-reads the record under lock immediately before deletion; if the record is not found or is locked by another job, a 422 business error is returned (OES0115 / Y3U9999 / OEM0004).
     * @param contractNumber  (required)
     */
    void deleteContractOrder(Integer contractNumber);

    /**
     * Get a single contract order header by contract number (legacy Display mode)
     * Retrieves a contract header record by its contract number. Returns 422 if the record is not found (OES0115), locked by another job (Y3U9999), or otherwise unavailable (OEM0004).
     * @param contractNumber  (required)
     * @return Contract order header detail
     */
    ContractOrderDto getContractOrder(Integer contractNumber);

    /**
     * List contract order headers for a customer with pagination and optional search (legacy Work with Orders list function)
     * Returns a paginated list of contract header records for the specified customer. When contractNumberSearch is provided, results are filtered to records whose contract number exactly matches or is prefixed by the entered value, with the exact match appearing first.
     * @param debtorCode Customer/debtor number identifying the customer whose contracts are listed. Fixed for the life of the work-with session. (required)
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param contractNumberSearch Optional contract number search/filter term. When supplied, the list is filtered to contracts whose number exactly matches or is prefixed by this value for the specified customer. (optional)
     * @return A page of contract order headers for the specified customer
     */
    ContractOrderPagedListDto listContractOrders(String debtorCode, Integer page, Integer size, String sort, Integer contractNumberSearch);

    /**
     * Change an existing contract order header (legacy Change/Edit mode)
     * Updates an existing contract header record identified by its contract number. The customer number, status code, and representative code are validated before the update is applied. To support optimistic concurrency, the backend re-reads the record under lock immediately before applying the update; if the record has been deleted or locked by another job between the initial load and the confirmed save, a 422 business error is returned. The request body must not include the contract number — it is supplied as the path parameter.
     * @param contractNumber  (required)
     * @param contractOrderUpdateRequestDto  (required)
     * @return The updated contract order header
     */
    ContractOrderDto updateContractOrder(Integer contractNumber, ContractOrderUpdateRequestDto contractOrderUpdateRequestDto);

    /**
     * Validate contract order header fields before confirming an add or change (legacy VALIDT pre-confirmation validation)
     * Performs the same field-level validation checks as the add and change operations — contract number non-zero, uniqueness on add, customer existence, status code existence, and representative code existence — and returns a structured result indicating success or the first business error encountered. Always returns HTTP 200; the frontend discriminates on the response structure. Pass isAddMode true when validating a new contract (triggers the duplicate-contract-number check).
     * @param contractNumber  (required)
     * @param contractOrderValidateRequestDto  (required)
     * @return Validation result — success or business-error payload, discriminated by structure. businessErrorCode and businessErrorMessage are present only when a validation rule failed.
     */
    ContractOrderValidateResultDto validateContractOrder(Integer contractNumber, ContractOrderValidateRequestDto contractOrderValidateRequestDto);
}
