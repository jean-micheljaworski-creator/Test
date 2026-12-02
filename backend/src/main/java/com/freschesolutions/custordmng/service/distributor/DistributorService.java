package com.freschesolutions.custordmng.service.distributor;

import com.freschesolutions.custordmng.dto.distributor.DistributorDto;
import com.freschesolutions.custordmng.dto.distributor.DistributorPagedListDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import java.util.List;
import java.util.Map;
import jakarta.annotation.Generated;

/**
 * Business operations behind the distributor endpoints (/api/v1/distributor), generated from the
 * program's OpenAPI contract - do not edit.
 * Implement this interface with exactly one @Service bean: the generated DistributorController
 * injects it as a required dependency. Signatures carry contract DTOs only - no HTTP types.
 * Signal business-rule failures (including "not found") by throwing BusinessRuleException
 * (mapped to 422); input validation (400) is enforced by the controller before these methods run.
 */
@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public interface DistributorService {

    /**
     * Get one distributor by code (legacy Select Distributor lookup function)
     * @param distributionCode The unique 2-character distributor code (required)
     * @return Distributor detail for the given code
     */
    DistributorDto getDistributor(String distributionCode);

    /**
     * List all distributors with pagination for selection (legacy Select Distributor lookup function)
     * @param page Zero-based page index. (optional, default to 0)
     * @param size Number of items per page (1 to 200). (optional, default to 20)
     * @param sort Sort expression, &#x60;property[,asc|desc]&#x60;. (optional)
     * @return One page of distributors from the distributor master file
     */
    DistributorPagedListDto listDistributors(Integer page, Integer size, String sort);
}
