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
 * Summary contract order header record as displayed in the contract list, containing the fields shown per subfile row.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class ContractOrderListItemDto {

  @NotNull @Min(value = 1) @Max(value = 999999) 
  @JsonProperty("contractNumber")

  private Integer contractNumber;

  @NotNull @Size(max = 11) 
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

  @NotNull @Size(max = 2) 
  @JsonProperty("status")

  private String status;

  @Size(max = 20) 
  @JsonProperty("statusDescription")

  private @Nullable String statusDescription;

  @NotNull 
  @JsonProperty("contractValue")

  private Double contractValue;

  public ContractOrderListItemDto() {
    super();
  }

}

