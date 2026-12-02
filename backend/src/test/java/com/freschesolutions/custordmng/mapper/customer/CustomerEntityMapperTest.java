package com.freschesolutions.custordmng.mapper.customer;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.freschesolutions.custordmng.dto.customer.CustomerCreateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerUpdateRequestDto;
import com.freschesolutions.custordmng.entity.CustsEntity;

@DisplayName("CustomerEntityMapper")
class CustomerEntityMapperTest {
    private CustomerEntityMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CustomerEntityMapper();
    }

    // -------------------------------------------------------------------------
    // Helper factories
    // -------------------------------------------------------------------------

    private CustomerCreateRequestDto buildCreateDto() {
        CustomerCreateRequestDto dto = new CustomerCreateRequestDto();
        dto.setCustomerCode("CUST001");
        dto.setName("Acme Corporation");
        dto.setStatementAccountCode("STMT001");
        dto.setRelatedAccountCode("REL001");
        dto.setTaxRegistration("TAX123456789");
        dto.setBankNumber(42);
        dto.setBankAccountNumber(987654321L);
        dto.setForexCode("USD");
        dto.setCustomerGroupCode("GR");
        dto.setRepCode("REP");
        dto.setDistributorCode("DS");
        dto.setTermsCode("NET");
        dto.setCreditLimit(5000.00);
        dto.setSettlementDiscountCode("SD1");
        dto.setInterestCode("INT");
        dto.setCreditGuarantee("GUARANTEE1");
        dto.setBackOrderStatus("Y");
        dto.setLanguageCode("E");
        dto.setDateLoaded(LocalDate.of(2024, 1, 15));
        dto.setLastSaleDate(LocalDate.of(2024, 6, 30));
        return dto;
    }

    private CustomerUpdateRequestDto buildUpdateDto() {
        CustomerUpdateRequestDto dto = new CustomerUpdateRequestDto();
        dto.setName("Updated Corporation");
        dto.setStatementAccountCode("STMT002");
        dto.setRelatedAccountCode("REL002");
        dto.setTaxRegistration("TAX987654321");
        dto.setBankNumber(99);
        dto.setBankAccountNumber(111222333L);
        dto.setForexCode("EUR");
        dto.setCustomerGroupCode("AB");
        dto.setRepCode("SA1");
        dto.setDistributorCode("DX");
        dto.setTermsCode("COD");
        dto.setCreditLimit(10000.50);
        dto.setSettlementDiscountCode("SD2");
        dto.setInterestCode("IN2");
        dto.setCreditGuarantee("GUARANTEE2");
        dto.setBackOrderStatus("N");
        dto.setLanguageCode("A");
        dto.setDateLoaded(LocalDate.of(2023, 3, 10));
        dto.setLastSaleDate(LocalDate.of(2024, 9, 20));
        return dto;
    }

    private CustsEntity buildExistingEntity() {
        CustsEntity entity = new CustsEntity();
        entity.setCustomerCode("CUST001");
        entity.setName("Old Name");
        entity.setStatementAccountCode("OLD_STMT");
        entity.setRelatedAccountCode("OLD_REL");
        entity.setTaxRegistration("OLD_TAX");
        entity.setBankNumber(1);
        entity.setBankAccountNumber(100L);
        entity.setForexCode("ZAR");
        entity.setCustomerGroupCode("OL");
        entity.setRepCode("OLD");
        entity.setDistributorCode("OD");
        entity.setTermsCode("OLD");
        entity.setCreditLimit(BigDecimal.valueOf(1000));
        entity.setSettlementDiscountCode("OSD");
        entity.setInterestCode("OIN");
        entity.setCreditGuarantee("OLDGUARANTY");
        entity.setBackOrderStatus("N");
        entity.setLanguageCode("Z");
        entity.setDateLoaded(LocalDate.of(2020, 1, 1));
        entity.setModifiedDate(LocalDate.of(2020, 2, 1));
        entity.setLastSaleDate(LocalDate.of(2020, 5, 5));
        return entity;
    }

    // =========================================================================
    // toNewEntity
    // =========================================================================

    @Nested
    @DisplayName("toNewEntity")
    class ToNewEntity {
        @Test
        @DisplayName("maps all non-null fields correctly from create DTO")
        void mapsAllFieldsCorrectly() {
            CustomerCreateRequestDto dto = buildCreateDto();

            CustsEntity entity = mapper.toNewEntity(dto);

            assertNotNull(entity);
            assertEquals("CUST001", entity.getCustomerCode());
            assertEquals("Acme Corporation", entity.getName());
            assertEquals("STMT001", entity.getStatementAccountCode());
            assertEquals("REL001", entity.getRelatedAccountCode());
            assertEquals("TAX123456789", entity.getTaxRegistration());
            assertEquals(42, entity.getBankNumber());
            assertEquals(987654321L, entity.getBankAccountNumber());
            assertEquals("USD", entity.getForexCode());
            assertEquals("GR", entity.getCustomerGroupCode());
            assertEquals("REP", entity.getRepCode());
            assertEquals("DS", entity.getDistributorCode());
            assertEquals("NET", entity.getTermsCode());
            assertEquals(BigDecimal.valueOf(5000.00), entity.getCreditLimit());
            assertEquals("SD1", entity.getSettlementDiscountCode());
            assertEquals("INT", entity.getInterestCode());
            assertEquals("GUARANTEE1", entity.getCreditGuarantee());
            assertEquals("Y", entity.getBackOrderStatus());
            assertEquals("E", entity.getLanguageCode());
            assertEquals(LocalDate.of(2024, 1, 15), entity.getDateLoaded());
            assertEquals(LocalDate.of(2024, 6, 30), entity.getLastSaleDate());
        }

        @Test
        @DisplayName("sets modifiedDate to today regardless of DTO content")
        void setsModifiedDateToToday() {
            CustomerCreateRequestDto dto = buildCreateDto();
            LocalDate before = LocalDate.now();

            CustsEntity entity = mapper.toNewEntity(dto);

            LocalDate after = LocalDate.now();
            assertNotNull(entity.getModifiedDate());
            assertFalse(entity.getModifiedDate().isBefore(before));
            assertFalse(entity.getModifiedDate().isAfter(after));
        }

        @Test
        @DisplayName("defaults bankNumber to 0 when DTO bankNumber is null")
        void defaultsBankNumberToZeroWhenNull() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setBankNumber(null);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(0, entity.getBankNumber());
        }

        @Test
        @DisplayName("uses provided bankNumber when DTO bankNumber is not null")
        void usesBankNumberWhenProvided() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setBankNumber(7);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(7, entity.getBankNumber());
        }

        @Test
        @DisplayName("defaults bankAccountNumber to 0L when DTO bankAccountNumber is null")
        void defaultsBankAccountNumberToZeroWhenNull() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setBankAccountNumber(null);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(0L, entity.getBankAccountNumber());
        }

        @Test
        @DisplayName("uses provided bankAccountNumber when DTO bankAccountNumber is not null")
        void usesBankAccountNumberWhenProvided() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setBankAccountNumber(999888777L);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(999888777L, entity.getBankAccountNumber());
        }

        @Test
        @DisplayName("defaults creditLimit to BigDecimal.ZERO when DTO creditLimit is null")
        void defaultsCreditLimitToZeroWhenNull() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setCreditLimit(null);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(BigDecimal.ZERO, entity.getCreditLimit());
        }

        @Test
        @DisplayName("converts creditLimit from Double to BigDecimal when not null")
        void convertsCreditLimitToBigDecimal() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setCreditLimit(12345.67);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(BigDecimal.valueOf(12345.67), entity.getCreditLimit());
        }

        @Test
        @DisplayName("defaults dateLoaded to today when DTO dateLoaded is null")
        void defaultsDateLoadedToTodayWhenNull() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setDateLoaded(null);
            LocalDate before = LocalDate.now();

            CustsEntity entity = mapper.toNewEntity(dto);

            LocalDate after = LocalDate.now();
            assertNotNull(entity.getDateLoaded());
            assertFalse(entity.getDateLoaded().isBefore(before));
            assertFalse(entity.getDateLoaded().isAfter(after));
        }

        @Test
        @DisplayName("uses provided dateLoaded when DTO dateLoaded is not null")
        void usesDateLoadedWhenProvided() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setDateLoaded(LocalDate.of(2022, 5, 10));

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(LocalDate.of(2022, 5, 10), entity.getDateLoaded());
        }

        @Test
        @DisplayName("sets lastSaleDate to null when DTO lastSaleDate is null")
        void setsLastSaleDateToNullWhenNull() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setLastSaleDate(null);

            CustsEntity entity = mapper.toNewEntity(dto);

            assertNull(entity.getLastSaleDate());
        }

        @Test
        @DisplayName("uses provided lastSaleDate when DTO lastSaleDate is not null")
        void usesLastSaleDateWhenProvided() {
            CustomerCreateRequestDto dto = buildCreateDto();
            dto.setLastSaleDate(LocalDate.of(2024, 11, 1));

            CustsEntity entity = mapper.toNewEntity(dto);

            assertEquals(LocalDate.of(2024, 11, 1), entity.getLastSaleDate());
        }

        @Test
        @DisplayName("maps nullable string fields as null when DTO provides null values")
        void mapsNullableStringFieldsAsNull() {
            CustomerCreateRequestDto dto = new CustomerCreateRequestDto();
            dto.setCustomerCode("MIN001");
            dto.setName("Minimal Customer");
            // All optional fields remain null

            CustsEntity entity = mapper.toNewEntity(dto);

            assertNotNull(entity);
            assertEquals("MIN001", entity.getCustomerCode());
            assertEquals("Minimal Customer", entity.getName());
            assertNull(entity.getStatementAccountCode());
            assertNull(entity.getRelatedAccountCode());
            assertNull(entity.getTaxRegistration());
            assertEquals(0, entity.getBankNumber());
            assertEquals(0L, entity.getBankAccountNumber());
            assertNull(entity.getForexCode());
            assertNull(entity.getCustomerGroupCode());
            assertNull(entity.getRepCode());
            assertNull(entity.getDistributorCode());
            assertNull(entity.getTermsCode());
            assertEquals(BigDecimal.ZERO, entity.getCreditLimit());
            assertNull(entity.getSettlementDiscountCode());
            assertNull(entity.getInterestCode());
            assertNull(entity.getCreditGuarantee());
            assertNull(entity.getBackOrderStatus());
            assertNull(entity.getLanguageCode());
            assertNull(entity.getLastSaleDate());
        }

        @Test
        @DisplayName("throws NullPointerException when dto is null")
        void throwsNullPointerExceptionWhenDtoIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toNewEntity(null));
        }
    }

    // =========================================================================
    // applyUpdateToEntity
    // =========================================================================

    @Nested
    @DisplayName("applyUpdateToEntity")
    class ApplyUpdateToEntity {
        @Test
        @DisplayName("applies all non-null fields from update DTO to existing entity")
        void appliesAllFieldsCorrectly() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("Updated Corporation", entity.getName());
            assertEquals("STMT002", entity.getStatementAccountCode());
            assertEquals("REL002", entity.getRelatedAccountCode());
            assertEquals("TAX987654321", entity.getTaxRegistration());
            assertEquals(99, entity.getBankNumber());
            assertEquals(111222333L, entity.getBankAccountNumber());
            assertEquals("EUR", entity.getForexCode());
            assertEquals("AB", entity.getCustomerGroupCode());
            assertEquals("SA1", entity.getRepCode());
            assertEquals("DX", entity.getDistributorCode());
            assertEquals("COD", entity.getTermsCode());
            assertEquals(BigDecimal.valueOf(10000.50), entity.getCreditLimit());
            assertEquals("SD2", entity.getSettlementDiscountCode());
            assertEquals("IN2", entity.getInterestCode());
            assertEquals("GUARANTEE2", entity.getCreditGuarantee());
            assertEquals("N", entity.getBackOrderStatus());
            assertEquals("A", entity.getLanguageCode());
            assertEquals(LocalDate.of(2023, 3, 10), entity.getDateLoaded());
            assertEquals(LocalDate.of(2024, 9, 20), entity.getLastSaleDate());
        }

        @Test
        @DisplayName("does NOT modify customerCode on the existing entity")
        void doesNotModifyCustomerCode() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("CUST001", entity.getCustomerCode());
        }

        @Test
        @DisplayName("sets modifiedDate to today unconditionally, ignoring any DTO value")
        void setsModifiedDateToToday() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            CustsEntity entity = buildExistingEntity();
            LocalDate before = LocalDate.now();

            mapper.applyUpdateToEntity(dto, entity);

            LocalDate after = LocalDate.now();
            assertNotNull(entity.getModifiedDate());
            assertFalse(entity.getModifiedDate().isBefore(before));
            assertFalse(entity.getModifiedDate().isAfter(after));
        }

        @Test
        @DisplayName("defaults bankNumber to 0 when DTO bankNumber is null")
        void defaultsBankNumberToZeroWhenNull() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setBankNumber(null);
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(0, entity.getBankNumber());
        }

        @Test
        @DisplayName("uses provided bankNumber when DTO bankNumber is not null")
        void usesBankNumberWhenProvided() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setBankNumber(55);
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(55, entity.getBankNumber());
        }

        @Test
        @DisplayName("defaults bankAccountNumber to 0L when DTO bankAccountNumber is null")
        void defaultsBankAccountNumberToZeroWhenNull() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setBankAccountNumber(null);
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(0L, entity.getBankAccountNumber());
        }

        @Test
        @DisplayName("uses provided bankAccountNumber when DTO bankAccountNumber is not null")
        void usesBankAccountNumberWhenProvided() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setBankAccountNumber(555666777L);
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(555666777L, entity.getBankAccountNumber());
        }

        @Test
        @DisplayName("defaults creditLimit to BigDecimal.ZERO when DTO creditLimit is null")
        void defaultsCreditLimitToZeroWhenNull() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setCreditLimit(null);
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.ZERO, entity.getCreditLimit());
        }

        @Test
        @DisplayName("converts creditLimit from Double to BigDecimal when not null")
        void convertsCreditLimitToBigDecimal() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setCreditLimit(75000.25);
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(BigDecimal.valueOf(75000.25), entity.getCreditLimit());
        }

        @Test
        @DisplayName("preserves entity dateLoaded when DTO dateLoaded is null")
        void preservesEntityDateLoadedWhenDtoIsNull() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setDateLoaded(null);
            CustsEntity entity = buildExistingEntity();
            LocalDate existingDateLoaded = entity.getDateLoaded();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(existingDateLoaded, entity.getDateLoaded());
        }

        @Test
        @DisplayName("uses DTO dateLoaded when provided")
        void usesDateLoadedWhenProvided() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setDateLoaded(LocalDate.of(2021, 7, 4));
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(LocalDate.of(2021, 7, 4), entity.getDateLoaded());
        }

        @Test
        @DisplayName("preserves entity lastSaleDate when DTO lastSaleDate is null")
        void preservesEntityLastSaleDateWhenDtoIsNull() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setLastSaleDate(null);
            CustsEntity entity = buildExistingEntity();
            LocalDate existingLastSaleDate = entity.getLastSaleDate();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(existingLastSaleDate, entity.getLastSaleDate());
        }

        @Test
        @DisplayName("uses DTO lastSaleDate when provided")
        void usesLastSaleDateWhenProvided() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            dto.setLastSaleDate(LocalDate.of(2024, 12, 31));
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals(LocalDate.of(2024, 12, 31), entity.getLastSaleDate());
        }

        @Test
        @DisplayName("applies null optional string fields from DTO overwriting existing entity values")
        void appliesNullOptionalStringFieldsFromDto() {
            CustomerUpdateRequestDto dto = new CustomerUpdateRequestDto();
            dto.setName("Minimal Update");
            // all optional fields remain null
            CustsEntity entity = buildExistingEntity();

            mapper.applyUpdateToEntity(dto, entity);

            assertEquals("Minimal Update", entity.getName());
            assertNull(entity.getStatementAccountCode());
            assertNull(entity.getRelatedAccountCode());
            assertNull(entity.getTaxRegistration());
            assertEquals(0, entity.getBankNumber());
            assertEquals(0L, entity.getBankAccountNumber());
            assertNull(entity.getForexCode());
            assertNull(entity.getCustomerGroupCode());
            assertNull(entity.getRepCode());
            assertNull(entity.getDistributorCode());
            assertNull(entity.getTermsCode());
            assertEquals(BigDecimal.ZERO, entity.getCreditLimit());
            assertNull(entity.getSettlementDiscountCode());
            assertNull(entity.getInterestCode());
            assertNull(entity.getCreditGuarantee());
            assertNull(entity.getBackOrderStatus());
            assertNull(entity.getLanguageCode());
        }

        @Test
        @DisplayName("throws NullPointerException when dto is null")
        void throwsNullPointerExceptionWhenDtoIsNull() {
            CustsEntity entity = buildExistingEntity();
            assertThrows(NullPointerException.class, () -> mapper.applyUpdateToEntity(null, entity));
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNullPointerExceptionWhenEntityIsNull() {
            CustomerUpdateRequestDto dto = buildUpdateDto();
            assertThrows(NullPointerException.class, () -> mapper.applyUpdateToEntity(dto, null));
        }
    }
}
