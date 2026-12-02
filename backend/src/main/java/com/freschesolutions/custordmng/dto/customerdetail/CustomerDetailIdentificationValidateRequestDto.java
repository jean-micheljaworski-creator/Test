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
 * Fields from the customer identification panel submitted for pre-save validation. The customer code is supplied as a path parameter.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailIdentificationValidateRequestDto {

  @NotNull @Size(min = 1, max = 40) 
  @JsonProperty("name")

  private String name;

  @Size(max = 2) 
  @JsonProperty("customerGroupCode")

  private @Nullable String customerGroupCode;

  @NotNull @Size(min = 1, max = 3) 
  @JsonProperty("repCode")

  private String repCode;

  @NotNull @Size(min = 1, max = 2) 
  @JsonProperty("distributorCode")

  private String distributorCode;

  public CustomerDetailIdentificationValidateRequestDto() {
    super();
  }

}

