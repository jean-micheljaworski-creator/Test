package com.freschesolutions.custordmng.controller.customergroup;

import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupDto;
import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupPagedListDto;
import com.freschesolutions.custordmng.exception.dto.ErrorMessageDto;
import org.springframework.lang.Nullable;
import com.freschesolutions.custordmng.exception.dto.ValidationErrorResponseDto;
import com.freschesolutions.custordmng.service.customergroup.CustomerGroupService;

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
@RequestMapping("/api/v1/customergroup")
@Tag(name = "customerGroup", description = "Customer group selection and lookup operations")
public class CustomerGroupController {

    private final CustomerGroupService service;

    public CustomerGroupController(CustomerGroupService service) {
        this.service = service;
    }

    /**
     * GET /customer-groups/{customerGroupCode} : Get one customer group by code (legacy Customer Group Selection row retrieval function)
     */
    @Operation(operationId = "getCustomerGroup", summary = "Get one customer group by code (legacy Customer Group Selection row retrieval function)")
    @GetMapping("/customer-groups/{customerGroupCode}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerGroupDto getCustomerGroup(
            @Size(min = 1, max = 2) @PathVariable("customerGroupCode") String customerGroupCode) {
        return service.getCustomerGroup(customerGroupCode);
    }

    /**
     * GET /customer-groups : List all customer groups with pagination (legacy Customer Group Selection list function)
     */
    @Operation(operationId = "listCustomerGroups", summary = "List all customer groups with pagination (legacy Customer Group Selection list function)")
    @GetMapping("/customer-groups")
    @ResponseStatus(HttpStatus.OK)
    public CustomerGroupPagedListDto listCustomerGroups(
            @Min(value = 0) @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @Min(value = 1) @Max(value = 200) @RequestParam(value = "size", required = false, defaultValue = "20") Integer size,
            @RequestParam(value = "sort", required = false) String sort) {
        return service.listCustomerGroups(page, size, sort);
    }
}
