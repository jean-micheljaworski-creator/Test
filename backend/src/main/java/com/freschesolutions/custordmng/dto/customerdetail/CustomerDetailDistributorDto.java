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
 * A distributor record from the distributor reference table.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailDistributorDto {

  @NotNull @Size(min = 1, max = 2) 
  @JsonProperty("distributionCode")

  private String distributionCode;

  @NotNull @Size(max = 34) 
  @JsonProperty("description")

  private String description;

  public CustomerDetailDistributorDto() {
    super();
  }

}

