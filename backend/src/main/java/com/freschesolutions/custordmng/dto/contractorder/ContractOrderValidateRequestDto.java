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
 * Input fields to validate before confirming an add or change operation. isAddMode must be true when validating a new contract so that the duplicate-contract-number check is applied.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class ContractOrderValidateRequestDto {

  @NotNull @Min(value = 1) @Max(value = 999999) 
  @JsonProperty("contractNumber")

  private Integer contractNumber;

  @NotNull 
  @JsonProperty("isAddMode")

  private Boolean isAddMode;

  @NotNull @Size(min = 1, max = 11) 
  @JsonProperty("debtorCode")

  private String debtorCode;

  @NotNull @Size(min = 1, max = 2) 
  @JsonProperty("status")

  private String status;

  @NotNull @Size(min = 1, max = 3) 
  @JsonProperty("repCode")

  private String repCode;

  public ContractOrderValidateRequestDto() {
    super();
  }

}

