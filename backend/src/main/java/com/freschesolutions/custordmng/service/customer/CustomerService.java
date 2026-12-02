package com.freschesolutions.custordmng.service.customer;

import com.freschesolutions.custordmng.dto.customer.CustomerCreateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerDto;
import com.freschesolutions.custordmng.dto.customer.CustomerPagedListDto;
import com.freschesolutions.custordmng.dto.customer.CustomerUpdateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerValidationResultDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the customer endpoints (/api/v1/customer), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated CustomerController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface CustomerService {

    /**
     * Create a new customer record (legacy Add mode)
     * Adds a new customer to the customer master file. The customer code must be unique. The dateLoaded field defaults to today if not supplied. All referential fields (customerGroupCode, repCode, distributorCode) are validated against their respective master files.
     * @param customerCreateRequestDto  (required)
     * @return Newly created customer record
     */
    CustomerDto createCustomer(CustomerCreateRequestDto customerCreateRequestDto);

    /**
     * Delete a customer record (legacy Delete mode)
     * Physically removes the customer master record identified by customerCode from the customer master file. The deletion is permanent and irreversible.
     * @param customerCode  (required)
     */
    void deleteCustomer(String customerCode);

    /**
     * Retrieve a single customer record by customer code (legacy Display mode)
     * Returns the full customer master record for the given customer code, including looked-up description fields for customer group, salesperson, and distributor. Used to populate the maintenance screen in Display, Change, and Delete modes.
     * @param customerCode  (required)
     * @return Customer detail record
     */
    CustomerDto getCustomer(String customerCode);

    /**
     * List customers with pagination and optional search filter (legacy Work with Customers list function)
     * Returns a paginated list of customer master records. The optional searchFilter parameter positions the list to customers whose code starts with the entered value, with exact matches first — mirroring the legacy prefix-match positioning behaviour.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param searchFilter Customer code prefix used to filter and position the list. Only customers whose code starts with this value are returned, with exact matches first. (optional)
     * @return One page of customer records
     */
    CustomerPagedListDto listCustomers(Integer page, Integer size, String sort, String searchFilter);

    /**
     * Update an existing customer record (legacy Change mode)
     * Updates the customer master record identified by customerCode. The customer code itself cannot be changed. The modifiedDate (Chg-Date) field is unconditionally set to today&#39;s date by the backend at commit time, regardless of any value supplied in the request — this is an enforced system timestamp. All referential fields (customerGroupCode, repCode, distributorCode) are validated against their respective master files. 
     * @param customerCode  (required)
     * @param customerUpdateRequestDto  (required)
     * @return Updated customer record
     */
    CustomerDto updateCustomer(String customerCode, CustomerUpdateRequestDto customerUpdateRequestDto);

    /**
     * Validate customer data before confirming a change (legacy pre-confirmation validation for Change mode)
     * Runs the same field-level validation checks as the Change mode confirmation step — customer name not blank, customer group exists, salesperson exists, distributor exists — and returns a structured result indicating success or the first failing business rule. Always returns HTTP 200; the frontend discriminates on the businessErrorCode field. 
     * @param customerCode  (required)
     * @param customerUpdateRequestDto  (required)
     * @return Validation result — success or first failing business rule, discriminated by businessErrorCode
     */
    CustomerValidationResultDto validateCustomerChange(String customerCode, CustomerUpdateRequestDto customerUpdateRequestDto);

    /**
     * Validate customer data before confirming a new customer addition (legacy pre-confirmation validation for Add mode)
     * Runs the same field-level validation checks as the Add mode confirmation step — customer code not blank, customer code not already in use, customer name not blank, customer group exists, salesperson exists, distributor exists — and returns a structured result indicating success or the first failing business rule. Always returns HTTP 200; the frontend discriminates on the businessErrorCode field. 
     * @param customerCreateRequestDto  (required)
     * @return Validation result — success or first failing business rule, discriminated by businessErrorCode
     */
    CustomerValidationResultDto validateCustomerCreate(CustomerCreateRequestDto customerCreateRequestDto);
}
