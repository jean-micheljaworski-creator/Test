package com.freschesolutions.custordmng.dto.customer;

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
 * CustomerValidationResultDto
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerValidationResultDto {

  @NotNull 
  @JsonProperty("valid")

  private Boolean valid;

  
  @JsonProperty("businessErrorCode")

  private @Nullable String businessErrorCode;

  
  @JsonProperty("businessErrorMessage")

  private @Nullable String businessErrorMessage;

  
  @JsonProperty("errorField")

  private @Nullable String errorField;

  public CustomerValidationResultDto() {
    super();
  }

}

