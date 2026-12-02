package com.freschesolutions.custordmng.mapper.customerdetail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailUpdateRequestDto;
import com.freschesolutions.custordmng.entity.CustsEntity;

@DisplayName("CustomerDetailMapper")
class CustomerDetailMapperTest {
    private CustomerDetailMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CustomerDetailMapper();
    }

    // ── Helper builders ─────────────────────────────────────────────────────

    /** Builds a fully-populated CustsEntity with known, distinct test values. */
    private CustsEntity buildFullEntity() {
        CustsEntity entity = new CustsEntity();
        entity.setCustomerCode("CUST001");
        entity.setName("Acme Supplies Ltd");
        entity.setStatementAccountCode("STMT001");
        entity.setRelatedAccountCode("REL001");
        entity.setTaxRegistration("TAX123456789");
        entity.setForexCode("USD");
        entity.setCustomerGroupCode("AB");
        entity.setRepCode("JDO");
        entity.setDistributorCode("D1");
        entity.setBankNumber(12345);
        entity.setBankAccountNumber(9876543210L);
        entity.setTermsCode("NET");
        entity.setSettlementDiscountCode("SD1");
        entity.setInterestCode("INT");
        entity.setCreditGuarantee("GUARANTEE");
        entity.setBackOrderStatus("Y");
        entity.setLanguageCode("E");
        entity.setDateLoaded(LocalDate.of(2020, 1, 15));
        entity.setModifiedDate(LocalDate.of(2023, 6, 30));
        entity.setLastSaleDate(LocalDate.of(2023, 11, 1));
        entity.setLastPaymentDate(LocalDate.of(2023, 10, 20));
        entity.setLastStatementDate(LocalDate.of(2023, 10, 31));
        entity.setCreditLimit(new BigDecimal("50000.00"));
        entity.setBalance(new BigDecimal("12345.67"));
        entity.setLastSaleAmount(new BigDecimal("1000.50"));
        entity.setLastPaymentAmount(new BigDecimal("500.25"));
        entity.setCurrentPaymentAmount(new BigDecimal("750.00"));
        entity.setCurrentClaimAmount(new BigDecimal("200.00"));
        entity.setCurrentSalesAmount(new BigDecimal("3000.00"));
        entity.setCurrentCostAmount(new BigDecimal("2000.00"));
        entity.setYearToDateSalesAmount(new BigDecimal("25000.00"));
        entity.setLastYearSalesAmount(new BigDecimal("30000.00"));
        entity.setCurrentAmount(new BigDecimal("8000.00"));
        entity.setAgeing030DaysAmount(new BigDecimal("1000.00"));
        entity.setAgeing060DaysAmount(new BigDecimal("2000.00"));
        entity.setAgeing090DaysAmount(new BigDecimal("3000.00"));
        entity.setAgeing120DaysAmount(new BigDecimal("500.00"));
        entity.setAgeing150DaysAmount(new BigDecimal("300.00"));
        entity.setAgeing180DaysAmount(new BigDecimal("100.00"));
        entity.setProspectNumber(42);
        return entity;
    }

    /** Builds a fully-populated CustomerDetailUpdateRequestDto with known, distinct test values. */
    private CustomerDetailUpdateRequestDto buildFullUpdateDto() {
        CustomerDetailUpdateRequestDto dto = new CustomerDetailUpdateRequestDto();
        dto.setName("Updated Customer Name");
        dto.setStatementAccountCode("UPDSTMT001");
        dto.setRelatedAccountCode("UPDREL001");
        dto.setTaxRegistration("UPDTAX123456");
        dto.setBankNumber(54321);
        dto.setBankAccountNumber(1234567890L);
        dto.setForexCode("EUR");
        dto.setCustomerGroupCode("XY");
        dto.setRepCode("SAL");
        dto.setDistributorCode("D2");
        dto.setTermsCode("COD");
        dto.setCreditLimit(75000.00);
        dto.setSettlementDiscountCode("SD2");
        dto.setInterestCode("I01");
        dto.setCreditGuarantee("BANK");
        dto.setBackOrderStatus("N");
        dto.setLanguageCode("A");
        dto.setDateLoaded(LocalDate.of(2021, 3, 10));
        dto.setModifiedDate(LocalDate.of(2024, 1, 5));
        dto.setLastSaleDate(LocalDate.of(2024, 2, 14));
        dto.setLastPaymentDate(LocalDate.of(2024, 2, 1));
        dto.setLastStatementDate(LocalDate.of(2024, 1, 31));
        dto.setBalance(9876.54);
        dto.setProspectNumber(99);
        dto.setLastSaleAmount(1500.75);
        dto.setLastPaymentAmount(600.50);
        dto.setCurrentPaymentAmount(800.00);
        dto.setCurrentClaimAmount(150.00);
        dto.setCurrentSalesAmount(4500.00);
        dto.setCurrentCostAmount(3000.00);
        dto.setYearToDateSalesAmount(35000.00);
        dto.setLastYearSalesAmount(28000.00);
        dto.setCurrentAmount(11000.00);
        dto.setAgeing030DaysAmount(1100.00);
        dto.setAgeing060DaysAmount(2200.00);
        dto.setAgeing090DaysAmount(3300.00);
        dto.setAgeing120DaysAmount(550.00);
        dto.setAgeing150DaysAmount(350.00);
        dto.setAgeing180DaysAmount(120.00);
        return dto;
    }

    // ── toDto ───────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("toDto")
    class ToDto {
        @Test
        @DisplayName("maps all identification string fields correctly")
        void mapsAllIdentificationStringFieldsCorrectly() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, "Alpha Beta Group", "John Doe", "Direct Express");

            assertNotNull(dto);
            assertEquals("CUST001", dto.getCustomerCode());
            assertEquals("Acme Supplies Ltd", dto.getName());
            assertEquals("STMT001", dto.getStatementAccountCode());
            assertEquals("REL001", dto.getRelatedAccountCode());
            assertEquals("TAX123456789", dto.getTaxRegistration());
            assertEquals("USD", dto.getForexCode());
            assertEquals("AB", dto.getCustomerGroupCode());
            assertEquals("JDO", dto.getRepCode());
            assertEquals("D1", dto.getDistributorCode());
        }

        @Test
        @DisplayName("maps bank number and bank account number correctly")
        void mapsBankNumberAndBankAccountNumberCorrectly() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals(Integer.valueOf(12345), dto.getBankNumber());
            assertEquals(Long.valueOf(9876543210L), dto.getBankAccountNumber());
        }

        @Test
        @DisplayName("maps resolved descriptions from reference tables")
        void mapsResolvedDescriptions() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, "Alpha Beta Group", "John Doe", "Direct Express");

            assertEquals("Alpha Beta Group", dto.getCustomerGroupDescription());
            assertEquals("John Doe", dto.getSalespersonName());
            assertEquals("Direct Express", dto.getDistributorName());
        }

        @Test
        @DisplayName("maps null resolved descriptions to null fields")
        void mapsNullResolvedDescriptionsToNull() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertNull(dto.getCustomerGroupDescription());
            assertNull(dto.getSalespersonName());
            assertNull(dto.getDistributorName());
        }

        @Test
        @DisplayName("maps balance and sales panel string fields correctly")
        void mapsBalanceSalesPanelStringFields() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals("NET", dto.getTermsCode());
            assertEquals("SD1", dto.getSettlementDiscountCode());
            assertEquals("INT", dto.getInterestCode());
            assertEquals("GUARANTEE", dto.getCreditGuarantee());
            assertEquals("Y", dto.getBackOrderStatus());
            assertEquals("E", dto.getLanguageCode());
        }

        @Test
        @DisplayName("maps date fields correctly when entity dates are non-null")
        void mapsDateFieldsWhenNonNull() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals(LocalDate.of(2020, 1, 15), dto.getDateLoaded());
            assertEquals(LocalDate.of(2023, 6, 30), dto.getModifiedDate());
            assertEquals(LocalDate.of(2023, 11, 1), dto.getLastSaleDate());
            assertEquals(LocalDate.of(2023, 10, 20), dto.getLastPaymentDate());
            assertEquals(LocalDate.of(2023, 10, 31), dto.getLastStatementDate());
        }

        @Test
        @DisplayName("maps null date fields to null without throwing")
        void mapsNullDateFieldsToNull() {
            CustsEntity entity = buildFullEntity();
            entity.setDateLoaded(null);
            entity.setModifiedDate(null);
            entity.setLastSaleDate(null);
            entity.setLastPaymentDate(null);
            entity.setLastStatementDate(null);

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertNull(dto.getDateLoaded());
            assertNull(dto.getModifiedDate());
            assertNull(dto.getLastSaleDate());
            assertNull(dto.getLastPaymentDate());
            assertNull(dto.getLastStatementDate());
        }

        @Test
        @DisplayName("maps BigDecimal financial fields to Double correctly")
        void mapsBigDecimalFinancialFieldsToDouble() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals(50000.00, dto.getCreditLimit());
            assertEquals(12345.67, dto.getBalance());
            assertEquals(1000.50, dto.getLastSaleAmount());
            assertEquals(500.25, dto.getLastPaymentAmount());
            assertEquals(750.00, dto.getCurrentPaymentAmount());
            assertEquals(200.00, dto.getCurrentClaimAmount());
            assertEquals(3000.00, dto.getCurrentSalesAmount());
            assertEquals(2000.00, dto.getCurrentCostAmount());
            assertEquals(25000.00, dto.getYearToDateSalesAmount());
            assertEquals(30000.00, dto.getLastYearSalesAmount());
            assertEquals(8000.00, dto.getCurrentAmount());
        }

        @Test
        @DisplayName("maps ageing amount fields correctly")
        void mapsAgeingAmountFields() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals(1000.00, dto.getAgeing030DaysAmount());
            assertEquals(2000.00, dto.getAgeing060DaysAmount());
            assertEquals(3000.00, dto.getAgeing090DaysAmount());
            assertEquals(500.00, dto.getAgeing120DaysAmount());
            assertEquals(300.00, dto.getAgeing150DaysAmount());
            assertEquals(100.00, dto.getAgeing180DaysAmount());
        }

        @Test
        @DisplayName("maps prospect number correctly")
        void mapsProspectNumber() {
            CustsEntity entity = buildFullEntity();

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals(Integer.valueOf(42), dto.getProspectNumber());
        }

        @Test
        @DisplayName("maps zero BigDecimal financial fields to 0.0 Double")
        void mapsZeroBigDecimalToZeroDouble() {
            CustsEntity entity = new CustsEntity();
            entity.setCustomerCode("ZERO001");
            entity.setName("Zero Customer");
            entity.setStatementAccountCode("");
            entity.setRelatedAccountCode("");
            entity.setTaxRegistration("");
            entity.setForexCode("");
            entity.setCustomerGroupCode("");
            entity.setRepCode("");
            entity.setDistributorCode("");
            entity.setBankNumber(0);
            entity.setBankAccountNumber(0L);
            entity.setTermsCode("");
            entity.setSettlementDiscountCode("");
            entity.setInterestCode("");
            entity.setCreditGuarantee("");
            entity.setBackOrderStatus("");
            entity.setLanguageCode("");
            entity.setProspectNumber(0);
            entity.setCreditLimit(BigDecimal.ZERO);
            entity.setBalance(BigDecimal.ZERO);
            entity.setLastSaleAmount(BigDecimal.ZERO);
            entity.setLastPaymentAmount(BigDecimal.ZERO);
            entity.setCurrentPaymentAmount(BigDecimal.ZERO);
            entity.setCurrentClaimAmount(BigDecimal.ZERO);
            entity.setCurrentSalesAmount(BigDecimal.ZERO);
            entity.setCurrentCostAmount(BigDecimal.ZERO);
            entity.setYearToDateSalesAmount(BigDecimal.ZERO);
            entity.setLastYearSalesAmount(BigDecimal.ZERO);
            entity.setCurrentAmount(BigDecimal.ZERO);
            entity.setAgeing030DaysAmount(BigDecimal.ZERO);
            entity.setAgeing060DaysAmount(BigDecimal.ZERO);
            entity.setAgeing090DaysAmount(BigDecimal.ZERO);
            entity.setAgeing120DaysAmount(BigDecimal.ZERO);
            entity.setAgeing150DaysAmount(BigDecimal.ZERO);
            entity.setAgeing180DaysAmount(BigDecimal.ZERO);

            CustomerDetailDto dto = mapper.toDto(entity, null, null, null);

            assertEquals(0.0, dto.getCreditLimit());
            assertEquals(0.0, dto.getBalance());
            assertEquals(0.0, dto.getLastSaleAmount());
            assertEquals(0.0, dto.getLastPaymentAmount());
            assertEquals(0.0, dto.getCurrentPaymentAmount());
            assertEquals(0.0, dto.getCurrentClaimAmount());
            assertEquals(0.0, dto.getCurrentSalesAmount());
            assertEquals(0.0, dto.getCurrentCostAmount());
            assertEquals(0.0, dto.getYearToDateSalesAmount());
            assertEquals(0.0, dto.getLastYearSalesAmount());
            assertEquals(0.0, dto.getCurrentAmount());
            assertEquals(0.0, dto.getAgeing030DaysAmount());
            assertEquals(0.0, dto.getAgeing060DaysAmount());
            assertEquals(0.0, dto.getAgeing090DaysAmount());
            assertEquals(0.0, dto.getAgeing120DaysAmount());
            assertEquals(0.0, dto.getAgeing150DaysAmount());
            assertEquals(0.0, dto.getAgeing180DaysAmount());
        }

        @Test
        @DisplayName("maps empty string entity fields to empty strings in DTO")
        void mapsEmptyStringEntityFieldsToEmptyStrings() {
            CustsEntity entity = new CustsEntity();
            entity.setCustomerCode("EMP001");
            entity.setName("");
            entity.setStatementAccountCode("");
            entity.setRelatedAccountCode("");
            entity.setTaxRegistration("");
            entity.setForexCode("");
            entity.setCustomerGroupCode("");
            entity.setRepCode("");
            entity.setDistributorCode("");
            entity.setBankNumber(0);
            entity.setBankAccountNumber(0L);
            entity.setTermsCode("");
            entity.setSettlementDiscountCode("");
            entity.setInterestCode("");
            entity.setCreditGuarantee("");
            entity.setBackOrderStatus("");
            entity.setLanguageCode("");
            entity.setProspectNumber(0);
            entity.setCreditLimit(BigDecimal.ZERO);
            entity.setBalance(BigDecimal.ZERO);
            entity.setLastSaleAmount(BigDecimal.ZERO);
            entity.setLastPaymentAmount(BigDecimal.ZERO);
            entity.setCurrentPaymentAmount(BigDecimal.ZERO);
            entity.setCurrentClaimAmount(BigDecimal.ZERO);
            entity.setCurrentSalesAmount(BigDecimal.ZERO);
            entity.setCurrentCostAmount(BigDecimal.ZERO);
            entity.setYearToDateSalesAmount(BigDecimal.ZERO);
            entity.setLastYearSalesAmount(BigDecimal.ZERO);
            entity.setCurrentAmount(BigDecimal.ZERO);
            entity.setAgeing030DaysAmount(BigDecimal.ZERO);
            entity.setAgeing060DaysAmount(BigDecimal.ZERO);
            entity.setAgeing090DaysAmount(BigDecimal.ZERO);
            entity.setAgeing120DaysAmount(BigDecimal.ZERO);
            entity.setAgeing150DaysAmount(BigDecimal.ZERO);
            entity.setAgeing180DaysAmount(BigDecimal.ZERO);

            CustomerDetailDto dto = mapper.toDto(entity, "", "", "");

            assertEquals("EMP001", dto.getCustomerCode());
            assertEquals("", dto.getName());
            assertEquals("", dto.getStatementAccountCode());
            assertEquals("", dto.getRelatedAccountCode());
            assertEquals("", dto.getTaxRegistration());
            assertEquals("", dto.getForexCode());
            assertEquals("", dto.getCustomerGroupCode());
            assertEquals("", dto.getRepCode());
            assertEquals("", dto.getDistributorCode());
            assertEquals("", dto.getTermsCode());
            assertEquals("", dto.getSettlementDiscountCode());
            assertEquals("", dto.getInterestCode());
            assertEquals("", dto.getCreditGuarantee());
            assertEquals("", dto.getBackOrderStatus());
            assertEquals("", dto.getLanguageCode());
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNpeWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toDto(null, "Desc", "Name", "Dist"));
        }
    }

    // ── applyUpdateToEntity ─────────────────────────────────────────────────

    @Nested
    @DisplayName("applyUpdateToEntity")
    class ApplyUpdateToEntity {
        @Test
        @DisplayName("maps all non-null DTO fields onto the entity correctly")
        void mapsAllNonNullDtoFieldsOntoEntity() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("Updated Customer Name", entity.getName());
            assertEquals("UPDSTMT001", entity.getStatementAccountCode());
            assertEquals("UPDREL001", entity.getRelatedAccountCode());
            assertEquals("UPDTAX123456", entity.getTaxRegistration());
            assertEquals(Integer.valueOf(54321), entity.getBankNumber());
            assertEquals(Long.valueOf(1234567890L), entity.getBankAccountNumber());
            assertEquals("EUR", entity.getForexCode());
            assertEquals("XY", entity.getCustomerGroupCode());
            assertEquals("SAL", entity.getRepCode());
            assertEquals("D2", entity.getDistributorCode());
        }

        @Test
        @DisplayName("maps balance and sales panel string fields onto entity correctly")
        void mapsBalanceSalesPanelStringFieldsOntoEntity() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("COD", entity.getTermsCode());
            assertEquals("SD2", entity.getSettlementDiscountCode());
            assertEquals("I01", entity.getInterestCode());
            assertEquals("BANK", entity.getCreditGuarantee());
            assertEquals("N", entity.getBackOrderStatus());
            assertEquals("A", entity.getLanguageCode());
        }

        @Test
        @DisplayName("maps creditLimit Double to BigDecimal correctly")
        void mapsCreditLimitDoubleToBigDecimal() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.valueOf(75000.00), entity.getCreditLimit());
        }

        @Test
        @DisplayName("maps date fields onto entity correctly when non-null")
        void mapsDateFieldsOntoEntityWhenNonNull() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(LocalDate.of(2021, 3, 10), entity.getDateLoaded());
            assertEquals(LocalDate.of(2024, 1, 5), entity.getModifiedDate());
            assertEquals(LocalDate.of(2024, 2, 14), entity.getLastSaleDate());
            assertEquals(LocalDate.of(2024, 2, 1), entity.getLastPaymentDate());
            assertEquals(LocalDate.of(2024, 1, 31), entity.getLastStatementDate());
        }

        @Test
        @DisplayName("maps null date fields to null on entity without throwing")
        void mapsNullDateFieldsToNullOnEntity() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            dto.setDateLoaded(null);
            dto.setModifiedDate(null);
            dto.setLastSaleDate(null);
            dto.setLastPaymentDate(null);
            dto.setLastStatementDate(null);
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertNull(entity.getDateLoaded());
            assertNull(entity.getModifiedDate());
            assertNull(entity.getLastSaleDate());
            assertNull(entity.getLastPaymentDate());
            assertNull(entity.getLastStatementDate());
        }

        @Test
        @DisplayName("maps all financial Double fields to BigDecimal correctly")
        void mapsFinancialDoubleFieldsToBigDecimal() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.valueOf(9876.54), entity.getBalance());
            assertEquals(BigDecimal.valueOf(1500.75), entity.getLastSaleAmount());
            assertEquals(BigDecimal.valueOf(600.50), entity.getLastPaymentAmount());
            assertEquals(BigDecimal.valueOf(800.00), entity.getCurrentPaymentAmount());
            assertEquals(BigDecimal.valueOf(150.00), entity.getCurrentClaimAmount());
            assertEquals(BigDecimal.valueOf(4500.00), entity.getCurrentSalesAmount());
            assertEquals(BigDecimal.valueOf(3000.00), entity.getCurrentCostAmount());
            assertEquals(BigDecimal.valueOf(35000.00), entity.getYearToDateSalesAmount());
            assertEquals(BigDecimal.valueOf(28000.00), entity.getLastYearSalesAmount());
            assertEquals(BigDecimal.valueOf(11000.00), entity.getCurrentAmount());
        }

        @Test
        @DisplayName("maps all ageing amount fields to BigDecimal correctly")
        void mapsAgeingAmountFieldsToBigDecimal() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.valueOf(1100.00), entity.getAgeing030DaysAmount());
            assertEquals(BigDecimal.valueOf(2200.00), entity.getAgeing060DaysAmount());
            assertEquals(BigDecimal.valueOf(3300.00), entity.getAgeing090DaysAmount());
            assertEquals(BigDecimal.valueOf(550.00), entity.getAgeing120DaysAmount());
            assertEquals(BigDecimal.valueOf(350.00), entity.getAgeing150DaysAmount());
            assertEquals(BigDecimal.valueOf(120.00), entity.getAgeing180DaysAmount());
        }

        @Test
        @DisplayName("maps prospect number correctly")
        void mapsProspectNumber() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(Integer.valueOf(99), entity.getProspectNumber());
        }

        @Test
        @DisplayName("null optional String fields default to empty string on entity")
        void nullOptionalStringFieldsDefaultToEmptyString() {
            CustomerDetailUpdateRequestDto dto = new CustomerDetailUpdateRequestDto();
            dto.setName("Required Name");
            dto.setRepCode("REP");
            dto.setDistributorCode("D1");
            dto.setProspectNumber(1);
            // all nullable String fields left null → should default to ""
            dto.setStatementAccountCode(null);
            dto.setRelatedAccountCode(null);
            dto.setTaxRegistration(null);
            dto.setForexCode(null);
            dto.setCustomerGroupCode(null);
            dto.setTermsCode(null);
            dto.setSettlementDiscountCode(null);
            dto.setInterestCode(null);
            dto.setCreditGuarantee(null);
            dto.setBackOrderStatus(null);
            dto.setLanguageCode(null);
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("", entity.getStatementAccountCode());
            assertEquals("", entity.getRelatedAccountCode());
            assertEquals("", entity.getTaxRegistration());
            assertEquals("", entity.getForexCode());
            assertEquals("", entity.getCustomerGroupCode());
            assertEquals("", entity.getTermsCode());
            assertEquals("", entity.getSettlementDiscountCode());
            assertEquals("", entity.getInterestCode());
            assertEquals("", entity.getCreditGuarantee());
            assertEquals("", entity.getBackOrderStatus());
            assertEquals("", entity.getLanguageCode());
        }

        @Test
        @DisplayName("null bankNumber defaults to 0 on entity")
        void nullBankNumberDefaultsToZero() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            dto.setBankNumber(null);
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(Integer.valueOf(0), entity.getBankNumber());
        }

        @Test
        @DisplayName("null bankAccountNumber defaults to 0L on entity")
        void nullBankAccountNumberDefaultsToZero() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            dto.setBankAccountNumber(null);
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(Long.valueOf(0L), entity.getBankAccountNumber());
        }

        @Test
        @DisplayName("null creditLimit defaults to BigDecimal.ZERO on entity")
        void nullCreditLimitDefaultsToBigDecimalZero() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            dto.setCreditLimit(null);
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.ZERO, entity.getCreditLimit());
        }

        @Test
        @DisplayName("null financial Double fields default to BigDecimal.ZERO on entity")
        void nullFinancialDoubleFieldsDefaultToBigDecimalZero() {
            CustomerDetailUpdateRequestDto dto = new CustomerDetailUpdateRequestDto();
            dto.setName("Required Name");
            dto.setRepCode("REP");
            dto.setDistributorCode("D1");
            dto.setProspectNumber(1);
            // all nullable financial fields left null → should default to ZERO
            dto.setBalance(null);
            dto.setLastSaleAmount(null);
            dto.setLastPaymentAmount(null);
            dto.setCurrentPaymentAmount(null);
            dto.setCurrentClaimAmount(null);
            dto.setCurrentSalesAmount(null);
            dto.setCurrentCostAmount(null);
            dto.setYearToDateSalesAmount(null);
            dto.setLastYearSalesAmount(null);
            dto.setCurrentAmount(null);
            dto.setAgeing030DaysAmount(null);
            dto.setAgeing060DaysAmount(null);
            dto.setAgeing090DaysAmount(null);
            dto.setAgeing120DaysAmount(null);
            dto.setAgeing150DaysAmount(null);
            dto.setAgeing180DaysAmount(null);
            CustsEntity entity = new CustsEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.ZERO, entity.getBalance());
            assertEquals(BigDecimal.ZERO, entity.getLastSaleAmount());
            assertEquals(BigDecimal.ZERO, entity.getLastPaymentAmount());
            assertEquals(BigDecimal.ZERO, entity.getCurrentPaymentAmount());
            assertEquals(BigDecimal.ZERO, entity.getCurrentClaimAmount());
            assertEquals(BigDecimal.ZERO, entity.getCurrentSalesAmount());
            assertEquals(BigDecimal.ZERO, entity.getCurrentCostAmount());
            assertEquals(BigDecimal.ZERO, entity.getYearToDateSalesAmount());
            assertEquals(BigDecimal.ZERO, entity.getLastYearSalesAmount());
            assertEquals(BigDecimal.ZERO, entity.getCurrentAmount());
            assertEquals(BigDecimal.ZERO, entity.getAgeing030DaysAmount());
            assertEquals(BigDecimal.ZERO, entity.getAgeing060DaysAmount());
            assertEquals(BigDecimal.ZERO, entity.getAgeing090DaysAmount());
            assertEquals(BigDecimal.ZERO, entity.getAgeing120DaysAmount());
            assertEquals(BigDecimal.ZERO, entity.getAgeing150DaysAmount());
            assertEquals(BigDecimal.ZERO, entity.getAgeing180DaysAmount());
        }

        @Test
        @DisplayName("customerCode on entity is not modified by applyUpdateToEntity")
        void customerCodeOnEntityIsNotModified() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();
            CustsEntity entity = new CustsEntity();
            entity.setCustomerCode("ORIG001");

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("ORIG001", entity.getCustomerCode());
        }

        @Test
        @DisplayName("throws NullPointerException when dto is null")
        void throwsNpeWhenDtoIsNull() {
            CustsEntity entity = new CustsEntity();

            assertThrows(NullPointerException.class, () -> mapper.applyUpdateToEntity(null, entity));
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNpeWhenEntityIsNull() {
            CustomerDetailUpdateRequestDto dto = buildFullUpdateDto();

            assertThrows(NullPointerException.class, () -> mapper.applyUpdateToEntity(dto, null));
        }
    }
}
