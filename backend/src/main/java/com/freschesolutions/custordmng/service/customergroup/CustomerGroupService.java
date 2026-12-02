package com.freschesolutions.custordmng.service.customergroup;

import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupDto;
import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupPagedListDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the customerGroup endpoints (/api/v1/customergroup), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated CustomerGroupController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface CustomerGroupService {

    /**
     * Get one customer group by code (legacy Customer Group Selection row retrieval function)
     * @param customerGroupCode Unique 2-character customer group code (required)
     * @return Customer group detail
     */
    CustomerGroupDto getCustomerGroup(String customerGroupCode);

    /**
     * List all customer groups with pagination (legacy Customer Group Selection list function)
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @return One page of customer groups
     */
    CustomerGroupPagedListDto listCustomerGroups(Integer page, Integer size, String sort);
}
