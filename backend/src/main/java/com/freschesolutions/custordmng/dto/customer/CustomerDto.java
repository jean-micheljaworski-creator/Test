package com.freschesolutions.custordmng.dto.customer;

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
 * CustomerDto
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDto {

  @NotNull @Size(min = 1, max = 11) 
  @JsonProperty("customerCode")

  private String customerCode;

  @NotNull @Size(min = 1, max = 40) 
  @JsonProperty("name")

  private String name;

  @Size(max = 11) 
  @JsonProperty("statementAccountCode")

  private @Nullable String statementAccountCode;

  @Size(max = 11) 
  @JsonProperty("relatedAccountCode")

  private @Nullable String relatedAccountCode;

  @Size(max = 15) 
  @JsonProperty("taxRegistration")

  private @Nullable String taxRegistration;

  
  @JsonProperty("bankNumber")

  private @Nullable Integer bankNumber;

  
  @JsonProperty("bankAccountNumber")

  private @Nullable Long bankAccountNumber;

  @Size(max = 3) 
  @JsonProperty("forexCode")

  private @Nullable String forexCode;

  @Size(max = 2) 
  @JsonProperty("customerGroupCode")

  private @Nullable String customerGroupCode;

  @Size(max = 40) 
  @JsonProperty("customerGroupDescription")

  private @Nullable String customerGroupDescription;

  @Size(max = 3) 
  @JsonProperty("repCode")

  private @Nullable String repCode;

  @Size(max = 34) 
  @JsonProperty("salespersonName")

  private @Nullable String salespersonName;

  @Size(max = 2) 
  @JsonProperty("distributorCode")

  private @Nullable String distributorCode;

  @Size(max = 34) 
  @JsonProperty("distributorName")

  private @Nullable String distributorName;

  @Size(max = 3) 
  @JsonProperty("termsCode")

  private @Nullable String termsCode;

  
  @JsonProperty("creditLimit")

  private @Nullable Double creditLimit;

  @Size(max = 3) 
  @JsonProperty("settlementDiscountCode")

  private @Nullable String settlementDiscountCode;

  @Size(max = 3) 
  @JsonProperty("interestCode")

  private @Nullable String interestCode;

  @Size(max = 10) 
  @JsonProperty("creditGuarantee")

  private @Nullable String creditGuarantee;

  @Size(max = 1) 
  @JsonProperty("backOrderStatus")

  private @Nullable String backOrderStatus;

  @Size(max = 1) 
  @JsonProperty("languageCode")

  private @Nullable String languageCode;

  @Valid 
  @JsonProperty("dateLoaded")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate dateLoaded;

  @Valid 
  @JsonProperty("modifiedDate")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate modifiedDate;

  @Valid 
  @JsonProperty("lastSaleDate")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate lastSaleDate;

  public CustomerDto() {
    super();
  }

}

