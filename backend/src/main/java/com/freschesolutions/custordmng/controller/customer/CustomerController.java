package com.freschesolutions.custordmng.controller.customer;

import com.freschesolutions.custordmng.dto.customer.CustomerCreateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerDto;
import com.freschesolutions.custordmng.dto.customer.CustomerPagedListDto;
import com.freschesolutions.custordmng.dto.customer.CustomerUpdateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerValidationResultDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.custordmng.service.customer.CustomerService;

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
@RequestMapping("/api/v1/customer")
@Tag(name = "customer", description = "Customer master maintenance operations")
public class CustomerController {

    private final CustomerService service;

    public CustomerController(CustomerService service) {
        this.service = service;
    }

    /**
     * POST /customers : Create a new customer record (legacy Add mode)
     */
    @Operation(operationId = "createCustomer", summary = "Create a new customer record (legacy Add mode)", description = "Adds a new customer to the customer master file. The customer code must be unique. The dateLoaded field defaults to today if not supplied. All referential fields (customerGroupCode, repCode, distributorCode) are validated against their respective master files.")
    @PostMapping("/customers")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDto createCustomer(
            @Valid @RequestBody CustomerCreateRequestDto customerCreateRequestDto) {
        return service.createCustomer(customerCreateRequestDto);
    }

    /**
     * DELETE /customers/{customerCode} : Delete a customer record (legacy Delete mode)
     */
    @Operation(operationId = "deleteCustomer", summary = "Delete a customer record (legacy Delete mode)", description = "Physically removes the customer master record identified by customerCode from the customer master file. The deletion is permanent and irreversible.")
    @DeleteMapping("/customers/{customerCode}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode) {
        service.deleteCustomer(customerCode);
    }

    /**
     * GET /customers/{customerCode} : Retrieve a single customer record by customer code (legacy Display mode)
     */
    @Operation(operationId = "getCustomer", summary = "Retrieve a single customer record by customer code (legacy Display mode)", description = "Returns the full customer master record for the given customer code, including looked-up description fields for customer group, salesperson, and distributor. Used to populate the maintenance screen in Display, Change, and Delete modes.")
    @GetMapping("/customers/{customerCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDto getCustomer(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode) {
        return service.getCustomer(customerCode);
    }

    /**
     * GET /customers : List customers with pagination and optional search filter (legacy Work with Customers list function)
     */
    @Operation(operationId = "listCustomers", summary = "List customers with pagination and optional search filter (legacy Work with Customers list function)", description = "Returns a paginated list of customer master records. The optional searchFilter parameter positions the list to customers whose code starts with the entered value, with exact matches first — mirroring the legacy prefix-match positioning behaviour.")
    @GetMapping("/customers")
    @ResponseStatus(HttpStatus.OK)
    public CustomerPagedListDto listCustomers(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Size(max = 11) @RequestParam(value = "searchFilter", required = false) String searchFilter) {
        return service.listCustomers(page, size, sort, searchFilter);
    }

    /**
     * PUT /customers/{customerCode} : Update an existing customer record (legacy Change mode)
     */
    @Operation(operationId = "updateCustomer", summary = "Update an existing customer record (legacy Change mode)", description = "Updates the customer master record identified by customerCode. The customer code itself cannot be changed. The modifiedDate (Chg-Date) field is unconditionally set to today's date by the backend at commit time, regardless of any value supplied in the request — this is an enforced system timestamp. All referential fields (customerGroupCode, repCode, distributorCode) are validated against their respective master files. ")
    @PutMapping("/customers/{customerCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDto updateCustomer(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode,
            @Valid @RequestBody CustomerUpdateRequestDto customerUpdateRequestDto) {
        return service.updateCustomer(customerCode, customerUpdateRequestDto);
    }

    /**
     * POST /customers/{customerCode}/actions/validate-change : Validate customer data before confirming a change (legacy pre-confirmation validation for Change mode)
     */
    @Operation(operationId = "validateCustomerChange", summary = "Validate customer data before confirming a change (legacy pre-confirmation validation for Change mode)", description = "Runs the same field-level validation checks as the Change mode confirmation step — customer name not blank, customer group exists, salesperson exists, distributor exists — and returns a structured result indicating success or the first failing business rule. Always returns HTTP 200; the frontend discriminates on the businessErrorCode field. ")
    @PostMapping("/customers/{customerCode}/actions/validate-change")
    @ResponseStatus(HttpStatus.OK)
    public CustomerValidationResultDto validateCustomerChange(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode,
            @Valid @RequestBody CustomerUpdateRequestDto customerUpdateRequestDto) {
        return service.validateCustomerChange(customerCode, customerUpdateRequestDto);
    }

    /**
     * POST /customers/actions/validate-create : Validate customer data before confirming a new customer addition (legacy pre-confirmation validation for Add mode)
     */
    @Operation(operationId = "validateCustomerCreate", summary = "Validate customer data before confirming a new customer addition (legacy pre-confirmation validation for Add mode)", description = "Runs the same field-level validation checks as the Add mode confirmation step — customer code not blank, customer code not already in use, customer name not blank, customer group exists, salesperson exists, distributor exists — and returns a structured result indicating success or the first failing business rule. Always returns HTTP 200; the frontend discriminates on the businessErrorCode field. ")
    @PostMapping("/customers/actions/validate-create")
    @ResponseStatus(HttpStatus.OK)
    public CustomerValidationResultDto validateCustomerCreate(
            @Valid @RequestBody CustomerCreateRequestDto customerCreateRequestDto) {
        return service.validateCustomerCreate(customerCreateRequestDto);
    }
}
