package com.freschesolutions.custordmng.controller.salesperson;

import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.dto.salesperson.SalespersonDto;
import com.freschesolutions.custordmng.dto.salesperson.SalespersonPagedListDto;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.custordmng.service.salesperson.SalespersonService;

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
@RequestMapping("/api/v1/salesperson")
@Tag(name = "salesperson", description = "Salesperson selection and lookup operations")
public class SalespersonController {

    private final SalespersonService service;

    public SalespersonController(SalespersonService service) {
        this.service = service;
    }

    /**
     * GET /salespersons/{personId} : Get one salesperson by code (legacy Select Salesperson lookup function)
     */
    @Operation(operationId = "getSalesperson", summary = "Get one salesperson by code (legacy Select Salesperson lookup function)", description = "Retrieves the salesperson record identified by the given salesperson code. Used by calling programs to confirm and retrieve the full details of a selected salesperson. Returns a 422 business error when no salesperson with the given code exists.")
    @GetMapping("/salespersons/{personId}")
    @ResponseStatus(HttpStatus.OK)
    public SalespersonDto getSalesperson(
            @Size(min = 1, max = 3) @PathVariable("personId") String personId) {
        return service.getSalesperson(personId);
    }

    /**
     * GET /salespersons : List all salespersons with pagination (legacy Salespersons Selection list function)
     */
    @Operation(operationId = "listSalespersons", summary = "List all salespersons with pagination (legacy Salespersons Selection list function)", description = "Returns a paginated list of all salespersons on file in ascending salesperson code order, mirroring the complete unfiltered contents of the salesperson master loaded at program start. No filter parameters are applied — every salesperson on file is included.")
    @GetMapping("/salespersons")
    @ResponseStatus(HttpStatus.OK)
    public SalespersonPagedListDto listSalespersons(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort) {
        return service.listSalespersons(page, size, sort);
    }
}
