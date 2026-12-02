package com.freschesolutions.custordmng.controller.customerdetail;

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
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.custordmng.service.customerdetail.CustomerDetailService;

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
@RequestMapping("/api/v1/customerdetail")
@Tag(name = "customerDetail", description = "Customer detail maintenance operations")
public class CustomerDetailController {

    private final CustomerDetailService service;

    public CustomerDetailController(CustomerDetailService service) {
        this.service = service;
    }

    /**
     * GET /customers/{customerCode} : Retrieve a customer record by customer code (legacy View/load customer record function)
     */
    @Operation(operationId = "getCustomer", summary = "Retrieve a customer record by customer code (legacy View/load customer record function)", description = "Retrieves the full customer record from the customer master file, including all identification, balance, credit, sales history, and aging fields. Also resolves the customer group description, salesperson name, and distributor name from their respective reference tables. Used to populate both the identification panel and the balance/sales panel before editing.")
    @GetMapping("/customers/{customerCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailDto getCustomer(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode) {
        return service.getCustomer(customerCode);
    }

    /**
     * GET /customer-groups/{customerGroupCode} : Retrieve a customer group by code (legacy Customer Group Selection lookup function)
     */
    @Operation(operationId = "getCustomerGroup", summary = "Retrieve a customer group by code (legacy Customer Group Selection lookup function)", description = "Retrieves a single customer group record by its code, used to resolve and display the group description after a selection is made in the customer group lookup.")
    @GetMapping("/customer-groups/{customerGroupCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailCustomerGroupDto getCustomerGroup(
            @Size(min = 1, max = 2) @PathVariable("customerGroupCode") String customerGroupCode) {
        return service.getCustomerGroup(customerGroupCode);
    }

    /**
     * GET /distributors/{distributionCode} : Retrieve a distributor by code (legacy Distributor Selection lookup function)
     */
    @Operation(operationId = "getDistributor", summary = "Retrieve a distributor by code (legacy Distributor Selection lookup function)", description = "Retrieves a single distributor record by its code, used to resolve and display the distributor name after a selection is made in the distributor lookup.")
    @GetMapping("/distributors/{distributionCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailDistributorDto getDistributor(
            @Size(min = 1, max = 2) @PathVariable("distributionCode") String distributionCode) {
        return service.getDistributor(distributionCode);
    }

    /**
     * GET /prospect-customers/{customerNumber} : Retrieve a prospect/customer record by number (legacy Prospect/Customer Selection lookup function)
     */
    @Operation(operationId = "getProspectCustomer", summary = "Retrieve a prospect/customer record by number (legacy Prospect/Customer Selection lookup function)", description = "Retrieves a single prospect/customer record by its number, used to confirm the linked prospect/customer number exists and to display the associated company name after a selection is made in the prospect/customer lookup.")
    @GetMapping("/prospect-customers/{customerNumber}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailProspectCustomerDto getProspectCustomer(
            @Min(value = 1) @Max(value = 99999) @PathVariable("customerNumber") Integer customerNumber) {
        return service.getProspectCustomer(customerNumber);
    }

    /**
     * GET /salespersons/{personId} : Retrieve a salesperson by code (legacy Salesperson Selection lookup function)
     */
    @Operation(operationId = "getSalesperson", summary = "Retrieve a salesperson by code (legacy Salesperson Selection lookup function)", description = "Retrieves a single salesperson record by their code, used to resolve and display the salesperson name after a selection is made in the salesperson lookup.")
    @GetMapping("/salespersons/{personId}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailSalespersonDto getSalesperson(
            @Size(min = 1, max = 3) @PathVariable("personId") String personId) {
        return service.getSalesperson(personId);
    }

    /**
     * GET /customer-groups : List customer groups with pagination (legacy Customer Group Selection lookup function)
     */
    @Operation(operationId = "listCustomerGroups", summary = "List customer groups with pagination (legacy Customer Group Selection lookup function)", description = "Returns a paginated list of customer groups for use in the customer group lookup. Supports an optional search filter to narrow results by group code or description.")
    @GetMapping("/customer-groups")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailCustomerGroupPagedListDto listCustomerGroups(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Size(max = 40) @RequestParam(value = "searchFilter", required = false) String searchFilter) {
        return service.listCustomerGroups(page, size, sort, searchFilter);
    }

    /**
     * GET /distributors : List distributors with pagination (legacy Distributor Selection lookup function)
     */
    @Operation(operationId = "listDistributors", summary = "List distributors with pagination (legacy Distributor Selection lookup function)", description = "Returns a paginated list of distributor records for use in the distributor lookup. Supports an optional search filter to narrow results by distributor code or name.")
    @GetMapping("/distributors")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailDistributorPagedListDto listDistributors(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Size(max = 34) @RequestParam(value = "searchFilter", required = false) String searchFilter) {
        return service.listDistributors(page, size, sort, searchFilter);
    }

    /**
     * GET /prospect-customers : List prospect/customer records with pagination (legacy Prospect/Customer Selection lookup function)
     */
    @Operation(operationId = "listProspectCustomers", summary = "List prospect/customer records with pagination (legacy Prospect/Customer Selection lookup function)", description = "Returns a paginated list of prospect/customer records for use in the linked prospect/customer number lookup. Supports an optional search filter to narrow results by company name or customer number.")
    @GetMapping("/prospect-customers")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailProspectCustomerPagedListDto listProspectCustomers(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Size(max = 34) @RequestParam(value = "searchFilter", required = false) String searchFilter) {
        return service.listProspectCustomers(page, size, sort, searchFilter);
    }

    /**
     * GET /salespersons : List salespersons with pagination (legacy Salesperson Selection lookup function)
     */
    @Operation(operationId = "listSalespersons", summary = "List salespersons with pagination (legacy Salesperson Selection lookup function)", description = "Returns a paginated list of salesperson records for use in the salesperson lookup. Supports an optional search filter to narrow results by salesperson code or name.")
    @GetMapping("/salespersons")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailSalespersonPagedListDto listSalespersons(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort,
            @Size(max = 34) @RequestParam(value = "searchFilter", required = false) String searchFilter) {
        return service.listSalespersons(page, size, sort, searchFilter);
    }

    /**
     * PUT /customers/{customerCode} : Update an existing customer record (legacy Edit/update customer record function)
     */
    @Operation(operationId = "updateCustomer", summary = "Update an existing customer record (legacy Edit/update customer record function)", description = "Updates the customer master record with all fields from both the identification panel and the balance/sales panel. The request body must include all editable fields from both panels; the backend applies the same validation rules as the legacy program (customer code required, customer name required, customer group must exist if provided, salesperson must exist, distributor must exist, balance must not exceed credit limit, linked prospect/customer number must be non-zero and must exist in the prospect/customer reference). This operation only updates an existing record — it cannot create a new customer. ")
    @PutMapping("/customers/{customerCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailDto updateCustomer(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode,
            @Valid @RequestBody CustomerDetailUpdateRequestDto customerDetailUpdateRequestDto) {
        return service.updateCustomer(customerCode, customerDetailUpdateRequestDto);
    }

    /**
     * POST /customers/{customerCode}/actions/validate-balance-sales : Validate customer balance and sales panel fields before saving (legacy Screen 2 VALID2 pre-confirmation validation function)
     */
    @Operation(operationId = "validateCustomerBalanceSales", summary = "Validate customer balance and sales panel fields before saving (legacy Screen 2 VALID2 pre-confirmation validation function)", description = "Validates the user-entered fields from the customer balance/sales panel: the customer's current balance must not exceed the credit limit, and the linked prospect/customer number must be non-zero and must exist in the prospect/customer reference. Always returns HTTP 200; business validation failures are reported in the result body, not as error status codes. ")
    @PostMapping("/customers/{customerCode}/actions/validate-balance-sales")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailBalanceSalesValidateResultDto validateCustomerBalanceSales(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode,
            @Valid @RequestBody CustomerDetailBalanceSalesValidateRequestDto customerDetailBalanceSalesValidateRequestDto) {
        return service.validateCustomerBalanceSales(customerCode, customerDetailBalanceSalesValidateRequestDto);
    }

    /**
     * POST /customers/{customerCode}/actions/validate-identification : Validate customer identification panel fields before proceeding to the balance/sales panel (legacy Screen 1 VALID1 pre-confirmation validation function)
     */
    @Operation(operationId = "validateCustomerIdentification", summary = "Validate customer identification panel fields before proceeding to the balance/sales panel (legacy Screen 1 VALID1 pre-confirmation validation function)", description = "Validates the user-entered fields from the customer identification panel: customer code (required), customer name (required), customer group code (must exist in the customer group reference if non-blank), salesperson code (must exist in the salesperson reference), and distributor code (must exist in the distributor reference). Returns a structured result indicating whether validation passed or failed, along with resolved descriptions for the customer group, salesperson, and distributor when found. Always returns HTTP 200; business validation failures are reported in the result body, not as error status codes. ")
    @PostMapping("/customers/{customerCode}/actions/validate-identification")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDetailIdentificationValidateResultDto validateCustomerIdentification(
            @Size(min = 1, max = 11) @PathVariable("customerCode") String customerCode,
            @Valid @RequestBody CustomerDetailIdentificationValidateRequestDto customerDetailIdentificationValidateRequestDto) {
        return service.validateCustomerIdentification(customerCode, customerDetailIdentificationValidateRequestDto);
    }
}
