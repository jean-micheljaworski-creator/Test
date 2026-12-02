package com.freschesolutions.custordmng.dto.salesperson;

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
 * SalespersonDto
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class SalespersonDto {

  @NotNull @Size(min = 1, max = 3) 
  @JsonProperty("personId")

  private String personId;

  @NotNull @Size(min = 1, max = 34) 
  @JsonProperty("fullName")

  private String fullName;

  public SalespersonDto() {
    super();
  }

}

