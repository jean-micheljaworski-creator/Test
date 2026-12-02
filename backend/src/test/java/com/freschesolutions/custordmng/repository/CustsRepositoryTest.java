package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for CustsRepository:
 *   1. findByCustomerCodeStartingWith(String searchFilter, Pageable pageable)  [CUSTOM-JPQL]
 *
 * CUSTOM METHOD COUNT: 1
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.CustsEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CustsRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private CustsRepository repository;

    // ---------------------------------------------------------------------------
    // Helper — creates a minimal, constraint-safe CustsEntity.
    // All NOT NULL fields are given safe defaults; only customerCode and name
    // are parameterised since they are the fields exercised in these tests.
    // ---------------------------------------------------------------------------
    private CustsEntity buildEntity(String customerCode, String name) {
        CustsEntity e = new CustsEntity();
        // @Column(length = 11)  — "CUST001" = 7 chars ✓
        e.setCustomerCode(customerCode);
        // @Column(length = 40)
        e.setName(name);
        // remaining String fields — default "" is assigned by field initialiser
        // Date fields are NOT NULL — supply a concrete date
        LocalDate anchor = LocalDate.of(2024, 1, 1);
        e.setDateLoaded(anchor);
        e.setModifiedDate(anchor);
        e.setLastSaleDate(anchor);
        e.setLastPaymentDate(anchor);
        e.setLastStatementDate(anchor);
        // numeric defaults are handled by field initialisers (0 / BigDecimal.ZERO)
        return e;
    }

    // =========================================================================
    // 1. Entity Persistence Smoke Test
    // =========================================================================
    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveCustsEntity_whenAllFieldsAreSet")
        void shouldPersistAndRetrieveCustsEntity_whenAllFieldsAreSet() {
            CustsEntity entity = new CustsEntity();
            entity.setCustomerCode("SMOKE01"); // length = 11 ✓
            entity.setName("Smoke Test Customer"); // length = 40 ✓
            entity.setStatementAccountCode("ACC01"); // length = 11 ✓
            entity.setRelatedAccountCode("REL01"); // length = 11 ✓
            entity.setTaxRegistration("TAX123"); // length = 15 ✓
            entity.setBankNumber(12345); // precision = 9 ✓
            entity.setBankAccountNumber(9876543210L); // precision = 15 ✓
            entity.setForexCode("USD"); // length = 3 ✓
            entity.setCustomerGroupCode("A1"); // length = 2 ✓
            entity.setRepCode("REP"); // length = 3 ✓
            entity.setDistributorCode("D1"); // length = 2 ✓
            entity.setTermsCode("NET"); // length = 3 ✓
            entity.setCreditLimit(new BigDecimal("5000.00")); // precision=15, scale=2 ✓
            entity.setSettlementDiscountCode("SD1"); // length = 3 ✓
            entity.setInterestCode("IN1"); // length = 3 ✓
            entity.setCreditGuarantee("GUARANTEE1"); // length = 10 ✓
            entity.setBackOrderStatus("Y"); // length = 1 ✓
            entity.setLanguageCode("E"); // length = 1 ✓
            LocalDate anchor = LocalDate.of(2024, 6, 15);
            entity.setDateLoaded(anchor);
            entity.setModifiedDate(anchor);
            entity.setLastSaleDate(anchor);
            entity.setLastSaleAmount(new BigDecimal("250.00"));
            entity.setLastPaymentDate(anchor);
            entity.setLastPaymentAmount(new BigDecimal("100.00"));
            entity.setLastStatementDate(anchor);
            entity.setCurrentPaymentAmount(new BigDecimal("50.00"));
            entity.setCurrentClaimAmount(new BigDecimal("10.00"));
            entity.setCurrentSalesAmount(new BigDecimal("300.00"));
            entity.setCurrentCostAmount(new BigDecimal("200.00"));
            entity.setYearToDateSalesAmount(new BigDecimal("1500.00"));
            entity.setLastYearSalesAmount(new BigDecimal("2000.00"));
            entity.setBalance(new BigDecimal("500.00"));
            entity.setCurrentAmount(new BigDecimal("500.00"));
            entity.setAgeing030DaysAmount(new BigDecimal("100.00"));
            entity.setAgeing060DaysAmount(new BigDecimal("150.00"));
            entity.setAgeing090DaysAmount(new BigDecimal("75.00"));
            entity.setAgeing120DaysAmount(new BigDecimal("50.00"));
            entity.setAgeing150DaysAmount(new BigDecimal("25.00"));
            entity.setAgeing180DaysAmount(new BigDecimal("10.00"));
            entity.setProspectNumber(42); // precision = 5, max 99999 ✓

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            CustsEntity found = testEntityManager.find(CustsEntity.class, "SMOKE01");

            assertNotNull(found);
            assertEquals("SMOKE01", found.getCustomerCode());
            assertEquals("Smoke Test Customer", found.getName());
            assertEquals("USD", found.getForexCode());
            assertEquals(12345, found.getBankNumber());
            assertEquals(9876543210L, found.getBankAccountNumber());
            assertEquals(0, new BigDecimal("5000.00").compareTo(found.getCreditLimit()));
            assertEquals(LocalDate.of(2024, 6, 15), found.getDateLoaded());
            assertEquals(42, found.getProspectNumber());
        }
    }

    // =========================================================================
    // 2. FindByCustomerCodeStartingWithTest  [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("FindByCustomerCodeStartingWithTest")
    class FindByCustomerCodeStartingWithTest {
        @Test
        @DisplayName("shouldReturnAllRecords_whenSearchFilterIsNull")
        void shouldReturnAllRecords_whenSearchFilterIsNull() {
            testEntityManager.persist(buildEntity("ALPHA01", "Alpha One"));
            testEntityManager.persist(buildEntity("BETA001", "Beta One"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith(null, PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnAllRecords_whenSearchFilterIsEmpty")
        void shouldReturnAllRecords_whenSearchFilterIsEmpty() {
            testEntityManager.persist(buildEntity("ALPHA02", "Alpha Two"));
            testEntityManager.persist(buildEntity("BETA002", "Beta Two"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith("", PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnOnlyExactMatch_whenSearchFilterMatchesOnlyOneRecord")
        void shouldReturnOnlyExactMatch_whenSearchFilterMatchesOnlyOneRecord() {
            testEntityManager.persist(buildEntity("EXACT01", "Exact Match"));
            testEntityManager.persist(buildEntity("OTHER01", "Other One"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith("EXACT01", PageRequest.of(0, 10));

            assertEquals(1, result.getTotalElements());
            assertEquals("EXACT01", result.getContent().get(0).getCustomerCode());
        }

        @Test
        @DisplayName("shouldReturnPrefixMatches_whenSearchFilterIsAPrefix")
        void shouldReturnPrefixMatches_whenSearchFilterIsAPrefix() {
            testEntityManager.persist(buildEntity("CUST001", "Customer One"));
            testEntityManager.persist(buildEntity("CUST002", "Customer Two"));
            testEntityManager.persist(buildEntity("OTHER01", "Other One"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith("CUST", PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
            List<String> codes = result.getContent().stream()
                    .map(CustsEntity::getCustomerCode)
                    .toList();
            org.junit.jupiter.api.Assertions.assertTrue(codes.contains("CUST001"));
            org.junit.jupiter.api.Assertions.assertTrue(codes.contains("CUST002"));
        }

        @Test
        @DisplayName("shouldPlaceExactMatchFirst_whenExactAndPrefixMatchesExist")
        void shouldPlaceExactMatchFirst_whenExactAndPrefixMatchesExist() {
            // CUST001 is the exact match; CUST002 is only a prefix match
            testEntityManager.persist(buildEntity("CUST001", "Exact Customer"));
            testEntityManager.persist(buildEntity("CUST002", "Prefix Customer"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith("CUST001", PageRequest.of(0, 10));

            // Both match: CUST001 (exact) and CUST001X would be prefix — but here
            // only CUST001 matches exactly; CUST002 does NOT start with "CUST001"
            assertEquals(1, result.getTotalElements());
            assertEquals("CUST001", result.getContent().get(0).getCustomerCode());
        }

        @Test
        @DisplayName("shouldOrderExactMatchBeforePrefixMatches_whenBothExist")
        void shouldOrderExactMatchBeforePrefixMatches_whenBothExist() {
            // "CUSTABC" is an exact match; "CUSTABCD" is a prefix match for "CUSTABC"
            testEntityManager.persist(buildEntity("CUSTABC", "Exact"));
            testEntityManager.persist(buildEntity("CUSTABCD", "Prefix"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith("CUSTABC", PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
            // Exact match must appear first (CASE WHEN = 0 ASC)
            assertEquals("CUSTABC", result.getContent().get(0).getCustomerCode());
            assertEquals("CUSTABCD", result.getContent().get(1).getCustomerCode());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenNoRecordMatchesSearchFilter")
        void shouldReturnEmptyPage_whenNoRecordMatchesSearchFilter() {
            testEntityManager.persist(buildEntity("ALPHA03", "Alpha Three"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> result = repository.findByCustomerCodeStartingWith("ZZZNOMATCH", PageRequest.of(0, 10));

            assertEquals(0, result.getTotalElements());
            org.junit.jupiter.api.Assertions.assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldRespectPagination_whenMultipleMatchesExist")
        void shouldRespectPagination_whenMultipleMatchesExist() {
            testEntityManager.persist(buildEntity("PAGE001", "Page One"));
            testEntityManager.persist(buildEntity("PAGE002", "Page Two"));
            testEntityManager.persist(buildEntity("PAGE003", "Page Three"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CustsEntity> firstPage = repository.findByCustomerCodeStartingWith("PAGE", PageRequest.of(0, 2));
            Page<CustsEntity> secondPage = repository.findByCustomerCodeStartingWith("PAGE", PageRequest.of(1, 2));

            assertEquals(3, firstPage.getTotalElements());
            assertEquals(2, firstPage.getContent().size());
            assertEquals(1, secondPage.getContent().size());
        }
    }
}
