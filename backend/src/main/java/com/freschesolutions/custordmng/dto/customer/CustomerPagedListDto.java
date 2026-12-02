package com.freschesolutions.custordmng.dto.customer;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.freschesolutions.custordmng.dto.customer.CustomerListItemDto;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * CustomerPagedListDto
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerPagedListDto {

  
  @JsonProperty("items")

  private List<@Valid CustomerListItemDto> items = new ArrayList<>();

  @NotNull 
  @JsonProperty("totalElements")

  private Long totalElements;

  @NotNull 
  @JsonProperty("totalPages")

  private Integer totalPages;

  @NotNull 
  @JsonProperty("page")

  private Integer page;

  @NotNull 
  @JsonProperty("size")

  private Integer size;

  public CustomerPagedListDto() {
    super();
  }

}

