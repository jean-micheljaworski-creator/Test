package com.freschesolutions.custordmng.dto.contractorder;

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
 * Full contract order header record as stored in the contract header master file, including all display fields resolved from reference files.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class ContractOrderDto {

  @NotNull @Min(value = 1) @Max(value = 999999) 
  @JsonProperty("contractNumber")

  private Integer contractNumber;

  @NotNull @Size(min = 1, max = 11) 
  @JsonProperty("debtorCode")

  private String debtorCode;

  @Size(max = 40) 
  @JsonProperty("customerName")

  private @Nullable String customerName;

  @Size(max = 20) 
  @JsonProperty("customerReference")

  private @Nullable String customerReference;

  @Valid 
  @JsonProperty("contractDate")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate contractDate;

  @NotNull @Size(min = 1, max = 2) 
  @JsonProperty("status")

  private String status;

  @Size(max = 20) 
  @JsonProperty("statusDescription")

  private @Nullable String statusDescription;

  @NotNull @Size(min = 1, max = 3) 
  @JsonProperty("repCode")

  private String repCode;

  @Size(max = 34) 
  @JsonProperty("representativeName")

  private @Nullable String representativeName;

  @NotNull 
  @JsonProperty("contractValue")

  private Double contractValue;

  @Size(max = 40) 
  @JsonProperty("addressLine1")

  private @Nullable String addressLine1;

  @Size(max = 40) 
  @JsonProperty("addressLine2")

  private @Nullable String addressLine2;

  @Size(max = 40) 
  @JsonProperty("addressLine3")

  private @Nullable String addressLine3;

  @Size(max = 40) 
  @JsonProperty("addressLine4")

  private @Nullable String addressLine4;

  @Size(max = 10) 
  @JsonProperty("postCode")

  private @Nullable String postCode;

  @Size(max = 3) 
  @JsonProperty("country")

  private @Nullable String country;

  public ContractOrderDto() {
    super();
  }

}

