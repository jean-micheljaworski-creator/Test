package com.freschesolutions.custordmng.dto.customerdetail;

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
 * Result of customer balance/sales panel validation. Always returned with HTTP 200. The frontend discriminates success from failure by the presence of businessErrorCode and businessErrorMessage.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailBalanceSalesValidateResultDto {

  @NotNull 
  @JsonProperty("valid")

  private Boolean valid;

  @Size(max = 7) 
  @JsonProperty("businessErrorCode")

  private @Nullable String businessErrorCode;

  
  @JsonProperty("businessErrorMessage")

  private @Nullable String businessErrorMessage;

  public CustomerDetailBalanceSalesValidateResultDto() {
    super();
  }

}

