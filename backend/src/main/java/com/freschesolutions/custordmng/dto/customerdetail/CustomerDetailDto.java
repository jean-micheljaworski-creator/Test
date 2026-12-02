package com.freschesolutions.custordmng.dto.customerdetail;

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
 * Full customer record including all identification, balance, credit, sales history, and aging fields, plus resolved descriptions for coded reference fields.
 */
@lombok.Data

@Generated(value = "org.openapitools.codegen.languages.SpringCodegen", comments = "Generator version: 7.23.0")
public class CustomerDetailDto {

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

  @Valid 
  @JsonProperty("lastPaymentDate")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate lastPaymentDate;

  @Valid 
  @JsonProperty("lastStatementDate")

  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private @Nullable LocalDate lastStatementDate;

  
  @JsonProperty("balance")

  private @Nullable Double balance;

  
  @JsonProperty("prospectNumber")

  private @Nullable Integer prospectNumber;

  
  @JsonProperty("lastSaleAmount")

  private @Nullable Double lastSaleAmount;

  
  @JsonProperty("lastPaymentAmount")

  private @Nullable Double lastPaymentAmount;

  
  @JsonProperty("currentPaymentAmount")

  private @Nullable Double currentPaymentAmount;

  
  @JsonProperty("currentClaimAmount")

  private @Nullable Double currentClaimAmount;

  
  @JsonProperty("currentSalesAmount")

  private @Nullable Double currentSalesAmount;

  
  @JsonProperty("currentCostAmount")

  private @Nullable Double currentCostAmount;

  
  @JsonProperty("yearToDateSalesAmount")

  private @Nullable Double yearToDateSalesAmount;

  
  @JsonProperty("lastYearSalesAmount")

  private @Nullable Double lastYearSalesAmount;

  
  @JsonProperty("currentAmount")

  private @Nullable Double currentAmount;

  
  @JsonProperty("ageing030DaysAmount")

  private @Nullable Double ageing030DaysAmount;

  
  @JsonProperty("ageing060DaysAmount")

  private @Nullable Double ageing060DaysAmount;

  
  @JsonProperty("ageing090DaysAmount")

  private @Nullable Double ageing090DaysAmount;

  
  @JsonProperty("ageing120DaysAmount")

  private @Nullable Double ageing120DaysAmount;

  
  @JsonProperty("ageing150DaysAmount")

  private @Nullable Double ageing150DaysAmount;

  
  @JsonProperty("ageing180DaysAmount")

  private @Nullable Double ageing180DaysAmount;

  public CustomerDetailDto() {
    super();
  }

}

