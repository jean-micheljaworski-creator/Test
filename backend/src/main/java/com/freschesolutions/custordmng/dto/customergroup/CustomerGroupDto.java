package com.freschesolutions.custordmng.dto.customergroup;

import java.net.URI;
import java.util.Objects;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonCreator;
import org.springframework.lang.Nullable;
import java.time.OffsetDateTime;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;


import java.util.*;
import jakarta.annotation.Generated;

/**
 * CustomerGroupDto
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerGroupDto {

  @NotNull @Size(min = 1, max = 2) 
  @JsonProperty("customerGroupCode")

  private String customerGroupCode;

  @NotNull @Size(min = 1, max = 40) 
  @JsonProperty("description")

  private String description;

  public CustomerGroupDto() {
    super();
  }

}

