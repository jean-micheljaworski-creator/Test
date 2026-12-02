package com.freschesolutions.custordmng.service.salesperson;

import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.dto.salesperson.SalespersonDto;
import com.freschesolutions.custordmng.dto.salesperson.SalespersonPagedListDto;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the salesperson endpoints (/api/v1/salesperson), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated SalespersonController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface SalespersonService {

    /**
     * Get one salesperson by code (legacy Select Salesperson lookup function)
     * Retrieves the salesperson record identified by the given salesperson code. Used by calling programs to confirm and retrieve the full details of a selected salesperson. Returns a 422 business error when no salesperson with the given code exists.
     * @param personId Unique 3-character salesperson code (required)
     * @return Salesperson detail
     */
    SalespersonDto getSalesperson(String personId);

    /**
     * List all salespersons with pagination (legacy Salespersons Selection list function)
     * Returns a paginated list of all salespersons on file in ascending salesperson code order, mirroring the complete unfiltered contents of the salesperson master loaded at program start. No filter parameters are applied — every salesperson on file is included.
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @return One page of salespersons
     */
    SalespersonPagedListDto listSalespersons(Integer page, Integer size, String sort);
}
