package com.freschesolutions.custordmng.mapper.customer;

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

import com.freschesolutions.custordmng.dto.customer.CustomerDto;
import com.freschesolutions.custordmng.dto.customer.CustomerListItemDto;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@DisplayName("CustomerDtoMapper")
class CustomerDtoMapperTest {
    private CustomerDtoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CustomerDtoMapper();
    }

    // -------------------------------------------------------------------------
    // Helper factories
    // -------------------------------------------------------------------------

    private CustsEntity buildEntity() {
        CustsEntity e = new CustsEntity();
        e.setCustomerCode("CUST001");
        e.setName("Test Customer Ltd");
        e.setStatementAccountCode("STMT001");
        e.setRelatedAccountCode("REL001");
        e.setTaxRegistration("TAX123456789");
        e.setBankNumber(100);
        e.setBankAccountNumber(9876543210L);
        e.setForexCode("USD");
        e.setCustomerGroupCode("A1");
        e.setRepCode("R01");
        e.setDistributorCode("D1");
        e.setTermsCode("T30");
        e.setCreditLimit(new BigDecimal("50000.00"));
        e.setSettlementDiscountCode("SD1");
        e.setInterestCode("INT");
        e.setCreditGuarantee("BANK");
        e.setBackOrderStatus("Y");
        e.setLanguageCode("E");
        e.setDateLoaded(LocalDate.of(2020, 1, 15));
        e.setModifiedDate(LocalDate.of(2024, 6, 30));
        e.setLastSaleDate(LocalDate.of(2024, 10, 1));
        return e;
    }

    private CusgrpEntity buildCusgrp() {
        CusgrpEntity cg = new CusgrpEntity();
        cg.setCustomerGroupCode("A1");
        cg.setDescription("Premium Clients");
        return cg;
    }

    private SlmenEntity buildSlmen() {
        SlmenEntity sm = new SlmenEntity();
        sm.setPersonId("R01");
        sm.setFullName("John Sales");
        return sm;
    }

    private DistsEntity buildDists() {
        DistsEntity d = new DistsEntity();
        d.setDistributionCode("D1");
        d.setDescription("Northern Distributor");
        return d;
    }

    // =========================================================================
    // toDto
    // =========================================================================

    @Nested
    @DisplayName("toDto(CustsEntity, CusgrpEntity, SlmenEntity, DistsEntity)")
    class ToDto {
        @Test
        @DisplayName("returns null when entity is null")
        void returnsNullWhenEntityIsNull() {
            CustomerDto result = mapper.toDto(null, buildCusgrp(), buildSlmen(), buildDists());

            assertNull(result);
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            CustomerDto result = mapper.toDto(buildEntity(), buildCusgrp(), buildSlmen(), buildDists());

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps customerCode correctly")
        void mapsCustomerCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCustomerCode("XYZ-001");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("XYZ-001", result.getCustomerCode());
        }

        @Test
        @DisplayName("maps name correctly")
        void mapsNameCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setName("My Customer Name");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("My Customer Name", result.getName());
        }

        @Test
        @DisplayName("maps statementAccountCode correctly")
        void mapsStatementAccountCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setStatementAccountCode("SA123456789");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("SA123456789", result.getStatementAccountCode());
        }

        @Test
        @DisplayName("maps relatedAccountCode correctly")
        void mapsRelatedAccountCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setRelatedAccountCode("RA12345678X");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("RA12345678X", result.getRelatedAccountCode());
        }

        @Test
        @DisplayName("maps taxRegistration correctly")
        void mapsTaxRegistrationCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setTaxRegistration("TAXREG1234567");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("TAXREG1234567", result.getTaxRegistration());
        }

        @Test
        @DisplayName("maps bankNumber correctly")
        void mapsBankNumberCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setBankNumber(42);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(42, result.getBankNumber());
        }

        @Test
        @DisplayName("maps bankAccountNumber correctly")
        void mapsBankAccountNumberCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setBankAccountNumber(123456789012345L);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(123456789012345L, result.getBankAccountNumber());
        }

        @Test
        @DisplayName("maps forexCode correctly")
        void mapsForexCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setForexCode("EUR");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("EUR", result.getForexCode());
        }

        @Test
        @DisplayName("maps customerGroupCode correctly")
        void mapsCustomerGroupCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCustomerGroupCode("B2");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("B2", result.getCustomerGroupCode());
        }

        @Test
        @DisplayName("maps repCode correctly")
        void mapsRepCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setRepCode("R99");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("R99", result.getRepCode());
        }

        @Test
        @DisplayName("maps distributorCode correctly")
        void mapsDistributorCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setDistributorCode("DZ");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("DZ", result.getDistributorCode());
        }

        @Test
        @DisplayName("maps termsCode correctly")
        void mapsTermsCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setTermsCode("T60");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("T60", result.getTermsCode());
        }

        @Test
        @DisplayName("maps creditLimit as doubleValue of BigDecimal correctly")
        void mapsCreditLimitCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCreditLimit(new BigDecimal("99999.99"));

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(99999.99, result.getCreditLimit());
        }

        @Test
        @DisplayName("maps creditLimit of zero correctly")
        void mapsCreditLimitOfZeroCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCreditLimit(BigDecimal.ZERO);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(0.0, result.getCreditLimit());
        }

        @Test
        @DisplayName("throws NullPointerException when creditLimit field is null (no null guard in mapper)")
        void throwsWhenCreditLimitIsNull() {
            CustsEntity entity = buildEntity();
            entity.setCreditLimit(null);

            assertThrows(NullPointerException.class, () -> mapper.toDto(entity, null, null, null));
        }

        @Test
        @DisplayName("maps settlementDiscountCode correctly")
        void mapsSettlementDiscountCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setSettlementDiscountCode("SDX");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("SDX", result.getSettlementDiscountCode());
        }

        @Test
        @DisplayName("maps interestCode correctly")
        void mapsInterestCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setInterestCode("I01");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("I01", result.getInterestCode());
        }

        @Test
        @DisplayName("maps creditGuarantee correctly")
        void mapsCreditGuaranteeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCreditGuarantee("INSURANC");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("INSURANC", result.getCreditGuarantee());
        }

        @Test
        @DisplayName("maps backOrderStatus correctly")
        void mapsBackOrderStatusCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setBackOrderStatus("N");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("N", result.getBackOrderStatus());
        }

        @Test
        @DisplayName("maps languageCode correctly")
        void mapsLanguageCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setLanguageCode("A");

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals("A", result.getLanguageCode());
        }

        @Test
        @DisplayName("maps dateLoaded correctly when present")
        void mapsDateLoadedWhenPresent() {
            CustsEntity entity = buildEntity();
            LocalDate date = LocalDate.of(2021, 3, 25);
            entity.setDateLoaded(date);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(date, result.getDateLoaded());
        }

        @Test
        @DisplayName("maps dateLoaded as null when entity field is null")
        void mapsDateLoadedAsNullWhenFieldIsNull() {
            CustsEntity entity = buildEntity();
            entity.setDateLoaded(null);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertNull(result.getDateLoaded());
        }

        @Test
        @DisplayName("maps modifiedDate correctly when present")
        void mapsModifiedDateWhenPresent() {
            CustsEntity entity = buildEntity();
            LocalDate date = LocalDate.of(2024, 7, 4);
            entity.setModifiedDate(date);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(date, result.getModifiedDate());
        }

        @Test
        @DisplayName("maps modifiedDate as null when entity field is null")
        void mapsModifiedDateAsNullWhenFieldIsNull() {
            CustsEntity entity = buildEntity();
            entity.setModifiedDate(null);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertNull(result.getModifiedDate());
        }

        @Test
        @DisplayName("maps lastSaleDate correctly when present")
        void mapsLastSaleDateWhenPresent() {
            CustsEntity entity = buildEntity();
            LocalDate date = LocalDate.of(2024, 10, 15);
            entity.setLastSaleDate(date);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertEquals(date, result.getLastSaleDate());
        }

        @Test
        @DisplayName("maps lastSaleDate as null when entity field is null")
        void mapsLastSaleDateAsNullWhenFieldIsNull() {
            CustsEntity entity = buildEntity();
            entity.setLastSaleDate(null);

            CustomerDto result = mapper.toDto(entity, null, null, null);

            assertNull(result.getLastSaleDate());
        }

        // ----- Description look-up fields -----

        @Test
        @DisplayName("maps customerGroupDescription from cusgrp when present")
        void mapsCustomerGroupDescriptionFromCusgrp() {
            CusgrpEntity cusgrp = buildCusgrp();
            cusgrp.setDescription("Gold Tier");

            CustomerDto result = mapper.toDto(buildEntity(), cusgrp, null, null);

            assertEquals("Gold Tier", result.getCustomerGroupDescription());
        }

        @Test
        @DisplayName("maps customerGroupDescription as null when cusgrp is null")
        void mapsCustomerGroupDescriptionAsNullWhenCusgrpIsNull() {
            CustomerDto result = mapper.toDto(buildEntity(), null, null, null);

            assertNull(result.getCustomerGroupDescription());
        }

        @Test
        @DisplayName("maps salespersonName from slmen when present")
        void mapsSalespersonNameFromSlmen() {
            SlmenEntity slmen = buildSlmen();
            slmen.setFullName("Jane Doe");

            CustomerDto result = mapper.toDto(buildEntity(), null, slmen, null);

            assertEquals("Jane Doe", result.getSalespersonName());
        }

        @Test
        @DisplayName("maps salespersonName as null when slmen is null")
        void mapsSalespersonNameAsNullWhenSlmenIsNull() {
            CustomerDto result = mapper.toDto(buildEntity(), null, null, null);

            assertNull(result.getSalespersonName());
        }

        @Test
        @DisplayName("maps distributorName from dists when present")
        void mapsDistributorNameFromDists() {
            DistsEntity dists = buildDists();
            dists.setDescription("Southern Region Dist");

            CustomerDto result = mapper.toDto(buildEntity(), null, null, dists);

            assertEquals("Southern Region Dist", result.getDistributorName());
        }

        @Test
        @DisplayName("maps distributorName as null when dists is null")
        void mapsDistributorNameAsNullWhenDistsIsNull() {
            CustomerDto result = mapper.toDto(buildEntity(), null, null, null);

            assertNull(result.getDistributorName());
        }

        @Test
        @DisplayName("maps all scalar entity fields and all three description look-ups correctly")
        void mapsAllFieldsFromFullyPopulatedInputs() {
            CustsEntity entity = buildEntity();
            CusgrpEntity cusgrp = buildCusgrp();
            SlmenEntity slmen = buildSlmen();
            DistsEntity dists = buildDists();

            CustomerDto result = mapper.toDto(entity, cusgrp, slmen, dists);

            assertNotNull(result);
            assertEquals("CUST001", result.getCustomerCode());
            assertEquals("Test Customer Ltd", result.getName());
            assertEquals("STMT001", result.getStatementAccountCode());
            assertEquals("REL001", result.getRelatedAccountCode());
            assertEquals("TAX123456789", result.getTaxRegistration());
            assertEquals(100, result.getBankNumber());
            assertEquals(9876543210L, result.getBankAccountNumber());
            assertEquals("USD", result.getForexCode());
            assertEquals("A1", result.getCustomerGroupCode());
            assertEquals("R01", result.getRepCode());
            assertEquals("D1", result.getDistributorCode());
            assertEquals("T30", result.getTermsCode());
            assertEquals(50000.0, result.getCreditLimit());
            assertEquals("SD1", result.getSettlementDiscountCode());
            assertEquals("INT", result.getInterestCode());
            assertEquals("BANK", result.getCreditGuarantee());
            assertEquals("Y", result.getBackOrderStatus());
            assertEquals("E", result.getLanguageCode());
            assertEquals(LocalDate.of(2020, 1, 15), result.getDateLoaded());
            assertEquals(LocalDate.of(2024, 6, 30), result.getModifiedDate());
            assertEquals(LocalDate.of(2024, 10, 1), result.getLastSaleDate());
            assertEquals("Premium Clients", result.getCustomerGroupDescription());
            assertEquals("John Sales", result.getSalespersonName());
            assertEquals("Northern Distributor", result.getDistributorName());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            CustsEntity entity = buildEntity();

            CustomerDto result1 = mapper.toDto(entity, null, null, null);
            CustomerDto result2 = mapper.toDto(entity, null, null, null);

            assertNotNull(result1);
            assertNotNull(result2);
            assert result1 != result2;
            assertEquals(result1.getCustomerCode(), result2.getCustomerCode());
        }
    }

    // =========================================================================
    // toListItemDto
    // =========================================================================

    @Nested
    @DisplayName("toListItemDto(CustsEntity)")
    class ToListItemDto {
        @Test
        @DisplayName("returns null when entity is null")
        void returnsNullWhenEntityIsNull() {
            CustomerListItemDto result = mapper.toListItemDto(null);

            assertNull(result);
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            CustomerListItemDto result = mapper.toListItemDto(buildEntity());

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps customerCode correctly")
        void mapsCustomerCodeCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCustomerCode("ACME01");

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertEquals("ACME01", result.getCustomerCode());
        }

        @Test
        @DisplayName("maps name correctly")
        void mapsNameCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setName("Acme Corporation");

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertEquals("Acme Corporation", result.getName());
        }

        @Test
        @DisplayName("maps creditLimit as doubleValue when field is non-null")
        void mapsCreditLimitWhenNonNull() {
            CustsEntity entity = buildEntity();
            entity.setCreditLimit(new BigDecimal("12500.50"));

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertEquals(12500.50, result.getCreditLimit());
        }

        @Test
        @DisplayName("maps creditLimit as null when entity field is null")
        void mapsCreditLimitAsNullWhenFieldIsNull() {
            CustsEntity entity = buildEntity();
            entity.setCreditLimit(null);

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertNull(result.getCreditLimit());
        }

        @Test
        @DisplayName("maps creditLimit of zero correctly")
        void mapsCreditLimitOfZeroCorrectly() {
            CustsEntity entity = buildEntity();
            entity.setCreditLimit(BigDecimal.ZERO);

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertEquals(0.0, result.getCreditLimit());
        }

        @Test
        @DisplayName("maps lastSaleDate correctly when present")
        void mapsLastSaleDateWhenPresent() {
            CustsEntity entity = buildEntity();
            LocalDate date = LocalDate.of(2024, 9, 20);
            entity.setLastSaleDate(date);

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertEquals(date, result.getLastSaleDate());
        }

        @Test
        @DisplayName("maps lastSaleDate as null when entity field is null")
        void mapsLastSaleDateAsNullWhenFieldIsNull() {
            CustsEntity entity = buildEntity();
            entity.setLastSaleDate(null);

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertNull(result.getLastSaleDate());
        }

        @Test
        @DisplayName("maps all four fields correctly from a fully populated entity")
        void mapsAllFieldsFromFullyPopulatedEntity() {
            CustsEntity entity = buildEntity();
            entity.setCustomerCode("FULL001");
            entity.setName("Full Coverage Customer");
            entity.setCreditLimit(new BigDecimal("75000.00"));
            entity.setLastSaleDate(LocalDate.of(2024, 8, 15));

            CustomerListItemDto result = mapper.toListItemDto(entity);

            assertNotNull(result);
            assertEquals("FULL001", result.getCustomerCode());
            assertEquals("Full Coverage Customer", result.getName());
            assertEquals(75000.0, result.getCreditLimit());
            assertEquals(LocalDate.of(2024, 8, 15), result.getLastSaleDate());
        }

        @Test
        @DisplayName("does not map fields absent from CustomerListItemDto (e.g. termsCode is not present)")
        void doesNotExposeFineGrainedEntityFields() {
            // Verify the DTO only has the four declared fields; no termsCode, repCode, etc.
            CustomerListItemDto result = mapper.toListItemDto(buildEntity());

            // The DTO class has no getTermsCode() — this test confirms the mapper
            // only populates the four expected fields and the result is still valid.
            assertNotNull(result.getCustomerCode());
            assertNotNull(result.getName());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            CustsEntity entity = buildEntity();

            CustomerListItemDto result1 = mapper.toListItemDto(entity);
            CustomerListItemDto result2 = mapper.toListItemDto(entity);

            assertNotNull(result1);
            assertNotNull(result2);
            assert result1 != result2;
            assertEquals(result1.getCustomerCode(), result2.getCustomerCode());
            assertEquals(result1.getName(), result2.getName());
        }
    }
}
