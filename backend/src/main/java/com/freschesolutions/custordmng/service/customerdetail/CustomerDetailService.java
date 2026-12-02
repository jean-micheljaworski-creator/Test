package com.freschesolutions.custordmng.service.customerdetail;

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
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the customerDetail endpoints (/api/v1/customerdetail), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated CustomerDetailController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface CustomerDetailService {

    /**
     * Retrieve a customer record by customer code (legacy View/load customer record function)
     * Retrieves the full customer record from the customer master file, including all identification, balance, credit, sales history, and aging fields. Also resolves the customer group description, salesperson name, and distributor name from their respective reference tables. Used to populate both the identification panel and the balance/sales panel before editing.
     * @param customerCode The unique customer code identifying the customer record to retrieve. (required)
     * @return Customer record retrieved successfully
     */
    CustomerDetailDto getCustomer(String customerCode);

    /**
     * Retrieve a customer group by code (legacy Customer Group Selection lookup function)
     * Retrieves a single customer group record by its code, used to resolve and display the group description after a selection is made in the customer group lookup.
     * @param customerGroupCode The 2-character customer group code. (required)
     * @return Customer group record
     */
    CustomerDetailCustomerGroupDto getCustomerGroup(String customerGroupCode);

    /**
     * Retrieve a distributor by code (legacy Distributor Selection lookup function)
     * Retrieves a single distributor record by its code, used to resolve and display the distributor name after a selection is made in the distributor lookup.
     * @param distributionCode The 2-character distributor code. (required)
     * @return Distributor record
     */
    CustomerDetailDistributorDto getDistributor(String distributionCode);

    /**
     * Retrieve a prospect/customer record by number (legacy Prospect/Customer Selection lookup function)
     * Retrieves a single prospect/customer record by its number, used to confirm the linked prospect/customer number exists and to display the associated company name after a selection is made in the prospect/customer lookup.
     * @param customerNumber The 5-digit prospect/customer number. (required)
     * @return Prospect/customer record
     */
    CustomerDetailProspectCustomerDto getProspectCustomer(Integer customerNumber);

    /**
     * Retrieve a salesperson by code (legacy Salesperson Selection lookup function)
     * Retrieves a single salesperson record by their code, used to resolve and display the salesperson name after a selection is made in the salesperson lookup.
     * @param personId The 3-character salesperson code. (required)
     * @return Salesperson record
     */
    CustomerDetailSalespersonDto getSalesperson(String personId);

    /**
     * List customer groups with pagination (legacy Customer Group Selection lookup function)
     * Returns a paginated list of customer groups for use in the customer group lookup. Supports an optional search filter to narrow results by group code or description.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param searchFilter Optional filter to narrow the customer group list by code or description. (optional)
     * @return One page of customer groups
     */
    CustomerDetailCustomerGroupPagedListDto listCustomerGroups(Integer page, Integer size, String sort, String searchFilter);

    /**
     * List distributors with pagination (legacy Distributor Selection lookup function)
     * Returns a paginated list of distributor records for use in the distributor lookup. Supports an optional search filter to narrow results by distributor code or name.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param searchFilter Optional filter to narrow the distributor list by code or description. (optional)
     * @return One page of distributors
     */
    CustomerDetailDistributorPagedListDto listDistributors(Integer page, Integer size, String sort, String searchFilter);

    /**
     * List prospect/customer records with pagination (legacy Prospect/Customer Selection lookup function)
     * Returns a paginated list of prospect/customer records for use in the linked prospect/customer number lookup. Supports an optional search filter to narrow results by company name or customer number.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param searchFilter Optional filter to narrow the prospect/customer list by company name or number. (optional)
     * @return One page of prospect/customer records
     */
    CustomerDetailProspectCustomerPagedListDto listProspectCustomers(Integer page, Integer size, String sort, String searchFilter);

    /**
     * List salespersons with pagination (legacy Salesperson Selection lookup function)
     * Returns a paginated list of salesperson records for use in the salesperson lookup. Supports an optional search filter to narrow results by salesperson code or name.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @param searchFilter Optional filter to narrow the salesperson list by code or name. (optional)
     * @return One page of salespersons
     */
    CustomerDetailSalespersonPagedListDto listSalespersons(Integer page, Integer size, String sort, String searchFilter);

    /**
     * Update an existing customer record (legacy Edit/update customer record function)
     * Updates the customer master record with all fields from both the identification panel and the balance/sales panel. The request body must include all editable fields from both panels; the backend applies the same validation rules as the legacy program (customer code required, customer name required, customer group must exist if provided, salesperson must exist, distributor must exist, balance must not exceed credit limit, linked prospect/customer number must be non-zero and must exist in the prospect/customer reference). This operation only updates an existing record — it cannot create a new customer. 
     * @param customerCode The unique customer code identifying the customer record to update. (required)
     * @param customerDetailUpdateRequestDto  (required)
     * @return Customer record updated successfully
     */
    CustomerDetailDto updateCustomer(String customerCode, CustomerDetailUpdateRequestDto customerDetailUpdateRequestDto);

    /**
     * Validate customer balance and sales panel fields before saving (legacy Screen 2 VALID2 pre-confirmation validation function)
     * Validates the user-entered fields from the customer balance/sales panel: the customer&#39;s current balance must not exceed the credit limit, and the linked prospect/customer number must be non-zero and must exist in the prospect/customer reference. Always returns HTTP 200; business validation failures are reported in the result body, not as error status codes. 
     * @param customerCode The unique customer code identifying the customer record being validated. (required)
     * @param customerDetailBalanceSalesValidateRequestDto  (required)
     * @return Validation result — success or business-error payload, discriminated by structure
     */
    CustomerDetailBalanceSalesValidateResultDto validateCustomerBalanceSales(String customerCode, CustomerDetailBalanceSalesValidateRequestDto customerDetailBalanceSalesValidateRequestDto);

    /**
     * Validate customer identification panel fields before proceeding to the balance/sales panel (legacy Screen 1 VALID1 pre-confirmation validation function)
     * Validates the user-entered fields from the customer identification panel: customer code (required), customer name (required), customer group code (must exist in the customer group reference if non-blank), salesperson code (must exist in the salesperson reference), and distributor code (must exist in the distributor reference). Returns a structured result indicating whether validation passed or failed, along with resolved descriptions for the customer group, salesperson, and distributor when found. Always returns HTTP 200; business validation failures are reported in the result body, not as error status codes. 
     * @param customerCode The unique customer code identifying the customer record being validated. (required)
     * @param customerDetailIdentificationValidateRequestDto  (required)
     * @return Validation result — success or business-error payload, discriminated by structure
     */
    CustomerDetailIdentificationValidateResultDto validateCustomerIdentification(String customerCode, CustomerDetailIdentificationValidateRequestDto customerDetailIdentificationValidateRequestDto);
}
