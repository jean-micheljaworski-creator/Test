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
 * A prospect/customer record from the prospect/customer reference file, used to validate and display the linked prospect/customer number on the customer balance/sales panel.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailProspectCustomerDto {

  @NotNull @Min(value = 1) @Max(value = 99999) 
  @JsonProperty("customerNumber")

  private Integer customerNumber;

  @NotNull @Size(max = 34) 
  @JsonProperty("companyName")

  private String companyName;

  public CustomerDetailProspectCustomerDto() {
    super();
  }

}

