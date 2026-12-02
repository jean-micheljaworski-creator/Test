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
 * Fields that may be changed on an existing contract order header. The contract number is supplied as the path parameter and must not be repeated here. The customer number, status code, and representative code are all validated against their reference files. The backend re-reads the record under lock before applying the update to guard against concurrent modification.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class ContractOrderUpdateRequestDto {

  @NotNull @Size(min = 1, max = 11) 
  @JsonProperty("debtorCode")

  private String debtorCode;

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

  @NotNull @Size(min = 1, max = 3) 
  @JsonProperty("repCode")

  private String repCode;

  
  @JsonProperty("contractValue")

  private @Nullable Double contractValue;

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

  public ContractOrderUpdateRequestDto() {
    super();
  }

}

