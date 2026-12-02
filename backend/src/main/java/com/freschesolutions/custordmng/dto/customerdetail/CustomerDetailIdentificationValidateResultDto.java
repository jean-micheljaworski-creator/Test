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
 * Result of customer identification panel validation. Always returned with HTTP 200. The frontend discriminates success from failure by the presence of businessErrorCode and businessErrorMessage.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailIdentificationValidateResultDto {

  @NotNull 
  @JsonProperty("valid")

  private Boolean valid;

  @Size(max = 40) 
  @JsonProperty("customerGroupDescription")

  private @Nullable String customerGroupDescription;

  @Size(max = 34) 
  @JsonProperty("salespersonName")

  private @Nullable String salespersonName;

  @Size(max = 34) 
  @JsonProperty("distributorName")

  private @Nullable String distributorName;

  @Size(max = 7) 
  @JsonProperty("businessErrorCode")

  private @Nullable String businessErrorCode;

  
  @JsonProperty("businessErrorMessage")

  private @Nullable String businessErrorMessage;

  public CustomerDetailIdentificationValidateResultDto() {
    super();
  }

}

