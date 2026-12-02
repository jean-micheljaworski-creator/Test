package com.freschesolutions.custordmng.controller.distributor;

import com.freschesolutions.custordmng.dto.distributor.DistributorDto;
import com.freschesolutions.custordmng.dto.distributor.DistributorPagedListDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.custordmng.service.distributor.DistributorService;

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
@RequestMapping("/api/v1/distributor")
@Tag(name = "distributor", description = "Distributor selection and lookup operations")
public class DistributorController {

    private final DistributorService service;

    public DistributorController(DistributorService service) {
        this.service = service;
    }

    /**
     * GET /distributors/{distributionCode} : Get one distributor by code (legacy Select Distributor lookup function)
     */
    @Operation(operationId = "getDistributor", summary = "Get one distributor by code (legacy Select Distributor lookup function)")
    @GetMapping("/distributors/{distributionCode}")
    @ResponseStatus(HttpStatus.OK)
    public DistributorDto getDistributor(
            @Size(min = 1, max = 2) @PathVariable("distributionCode") String distributionCode) {
        return service.getDistributor(distributionCode);
    }

    /**
     * GET /distributors : List all distributors with pagination for selection (legacy Select Distributor lookup function)
     */
    @Operation(operationId = "listDistributors", summary = "List all distributors with pagination for selection (legacy Select Distributor lookup function)")
    @GetMapping("/distributors")
    @ResponseStatus(HttpStatus.OK)
    public DistributorPagedListDto listDistributors(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort) {
        return service.listDistributors(page, size, sort);
    }
}
