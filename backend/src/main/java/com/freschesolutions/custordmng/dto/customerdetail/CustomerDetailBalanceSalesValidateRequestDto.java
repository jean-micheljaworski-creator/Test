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
 * Fields from the customer balance/sales panel submitted for pre-save validation. The customer code is supplied as a path parameter.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailBalanceSalesValidateRequestDto {

  
  @JsonProperty("creditLimit")

  private @Nullable Double creditLimit;

  
  @JsonProperty("balance")

  private @Nullable Double balance;

  @NotNull @Min(value = 1) @Max(value = 99999) 
  @JsonProperty("prospectNumber")

  private Integer prospectNumber;

  public CustomerDetailBalanceSalesValidateRequestDto() {
    super();
  }

}

