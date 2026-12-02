package com.freschesolutions.custordmng.dto.customer;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * CustomerListItemDto
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerListItemDto {

  @NotNull @Size(min = 1, max = 11) 
  @JsonProperty("customerCode")

  private String customerCode;

  @NotNull @Size(max = 40) 
  @JsonProperty("name")

  private String name;

  
  @JsonProperty("creditLimit")

  private @Nullable Double creditLimit;

  @Valid 
  @JsonProperty("lastSaleDate")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate lastSaleDate;

  public CustomerListItemDto() {
    super();
  }

}

