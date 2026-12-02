package com.freschesolutions.custordmng.dto.contractorder;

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
 * Result of the pre-confirmation validation. When valid is true all checks passed. When valid is false, businessErrorCode and businessErrorMessage identify the first failing rule. The frontend discriminates on the valid field.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class ContractOrderValidateResultDto {

  @NotNull 
  @JsonProperty("valid")

  private Boolean valid;

  
  @JsonProperty("businessErrorCode")

  private @Nullable String businessErrorCode;

  
  @JsonProperty("businessErrorMessage")

  private @Nullable String businessErrorMessage;

  public ContractOrderValidateResultDto() {
    super();
  }

}

