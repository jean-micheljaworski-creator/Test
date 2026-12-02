package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for Conhdrl1Repository:
 *   1. findByDebtorCode(String debtorCode, Pageable pageable)
 *                                                        [CUSTOM-JPQL]
 *   2. findByDebtorCodeAndContractNumberFrom(String debtorCode,
 *          Integer contractNumberSearch, Pageable pageable)
 *                                                        [CUSTOM-JPQL]
 *
 * CUSTOM METHOD COUNT: 2
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import com.freschesolutions.custordmng.entity.Conhdrl1Entity;
import com.freschesolutions.custordmng.entity.Conhdrl1EntityId;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class Conhdrl1RepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private Conhdrl1Repository repository;

    // ---------------------------------------------------------------------------
    // Helper — creates a minimal, constraint-safe Conhdrl1Entity.
    //
    // Field constraints (from @Column):
    //   contractNumber  — precision=6, scale=0 → max 999999 (Integer)
    //   debtorCode      — length=11
    //   customerReference — length=20, default=""
    //   contractDate    — LocalDate, NOT NULL (no converter)
    //   status          — length=2, default=""
    //   repCode         — length=3, default=""
    //   contractValue   — precision=13, scale=2 → max 99999999999.99, default=BigDecimal.ZERO
    //   addressLine1..4 — length=40, default=""
    //   postCode        — length=10, default=""
    //   country         — length=3, default=""
    // ---------------------------------------------------------------------------
    private Conhdrl1Entity buildEntity(String debtorCode, Integer contractNumber) {
        Conhdrl1Entity e = new Conhdrl1Entity();
        // @Id fields (composite key)
        e.setDebtorCode(debtorCode); // length=11 — callers must respect this
        e.setContractNumber(contractNumber); // precision=6, scale=0

        // NOT NULL field with no entity default — must be set explicitly
        e.setContractDate(LocalDate.of(2024, 6, 1));

        // All remaining NOT NULL String fields default to "" and
        // BigDecimal fields default to BigDecimal.ZERO in the entity — no further
        // assignment needed for a constraint-safe minimal record.
        return e;
    }

    // =========================================================================
    // 1. Entity Persistence Smoke Test
    // =========================================================================
    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveConhdrl1Entity_whenAllFieldsAreSet")
        void shouldPersistAndRetrieveConhdrl1Entity_whenAllFieldsAreSet() {
            Conhdrl1Entity entity = new Conhdrl1Entity();
            // @Id composite key
            entity.setDebtorCode("DEBTOR01"); // length=11 ✓ (8 chars)
            entity.setContractNumber(100001); // precision=6 ✓

            // NOT NULL fields
            entity.setCustomerReference("REF-SMOKE-001"); // length=20 ✓ (13 chars)
            entity.setContractDate(LocalDate.of(2024, 3, 15));
            entity.setStatus("AC"); // length=2 ✓
            entity.setRepCode("R01"); // length=3 ✓
            entity.setContractValue(new BigDecimal("12500.50")); // precision=13,scale=2 ✓
            entity.setAddressLine1("123 Main Street"); // length=40 ✓
            entity.setAddressLine2("Suite 4"); // length=40 ✓
            entity.setAddressLine3("District"); // length=40 ✓
            entity.setAddressLine4("Region"); // length=40 ✓
            entity.setPostCode("12345"); // length=10 ✓
            entity.setCountry("ZAF"); // length=3 ✓

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            Conhdrl1EntityId id = new Conhdrl1EntityId();
            id.setDebtorCode("DEBTOR01");
            id.setContractNumber(100001);
            Conhdrl1Entity found = testEntityManager.find(Conhdrl1Entity.class, id);

            assertNotNull(found);
            assertEquals("DEBTOR01", found.getDebtorCode());
            assertEquals(100001, found.getContractNumber());
            assertEquals("REF-SMOKE-001", found.getCustomerReference());
            assertEquals(LocalDate.of(2024, 3, 15), found.getContractDate());
            assertEquals("AC", found.getStatus());
            assertEquals("R01", found.getRepCode());
            assertTrue(new BigDecimal("12500.50").compareTo(found.getContractValue()) == 0);
            assertEquals("123 Main Street", found.getAddressLine1());
            assertEquals("ZAF", found.getCountry());
        }
    }

    // =========================================================================
    // 2. FindByDebtorCodeTest  [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("FindByDebtorCodeTest")
    class FindByDebtorCodeTest {
        @Test
        @DisplayName("shouldReturnMatchingRecords_whenDebtorCodeExists")
        void shouldReturnMatchingRecords_whenDebtorCodeExists() {
            testEntityManager.persist(buildEntity("CUST00001", 1001));
            testEntityManager.persist(buildEntity("CUST00001", 1002));
            testEntityManager.persist(buildEntity("CUST00002", 2001));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result = repository.findByDebtorCode("CUST00001", PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
            List<Integer> contractNumbers = result.getContent().stream()
                    .map(Conhdrl1Entity::getContractNumber)
                    .toList();
            assertTrue(contractNumbers.contains(1001));
            assertTrue(contractNumbers.contains(1002));
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenDebtorCodeDoesNotExist")
        void shouldReturnEmptyPage_whenDebtorCodeDoesNotExist() {
            testEntityManager.persist(buildEntity("CUST00003", 3001));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result = repository.findByDebtorCode("ZZZNOMATCH", PageRequest.of(0, 10));

            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldReturnResultsOrderedByDebtorCodeThenContractNumber")
        void shouldReturnResultsOrderedByDebtorCodeThenContractNumber() {
            // Insert out of natural order to verify ORDER BY
            testEntityManager.persist(buildEntity("CUST00004", 5003));
            testEntityManager.persist(buildEntity("CUST00004", 5001));
            testEntityManager.persist(buildEntity("CUST00004", 5002));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result = repository.findByDebtorCode("CUST00004", PageRequest.of(0, 10));

            assertEquals(3, result.getTotalElements());
            List<Integer> ordered = result.getContent().stream()
                    .map(Conhdrl1Entity::getContractNumber)
                    .toList();
            assertEquals(5001, ordered.get(0));
            assertEquals(5002, ordered.get(1));
            assertEquals(5003, ordered.get(2));
        }

        @Test
        @DisplayName("shouldRespectPagination_whenMultipleContractsExistForDebtorCode")
        void shouldRespectPagination_whenMultipleContractsExistForDebtorCode() {
            testEntityManager.persist(buildEntity("CUST00005", 6001));
            testEntityManager.persist(buildEntity("CUST00005", 6002));
            testEntityManager.persist(buildEntity("CUST00005", 6003));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> firstPage = repository.findByDebtorCode("CUST00005", PageRequest.of(0, 2));
            Page<Conhdrl1Entity> secondPage = repository.findByDebtorCode("CUST00005", PageRequest.of(1, 2));

            assertEquals(3, firstPage.getTotalElements());
            assertEquals(2, firstPage.getContent().size());
            assertEquals(1, secondPage.getContent().size());
        }
    }

    // =========================================================================
    // 3. FindByDebtorCodeAndContractNumberFromTest  [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("FindByDebtorCodeAndContractNumberFromTest")
    class FindByDebtorCodeAndContractNumberFromTest {
        @Test
        @DisplayName("shouldReturnAllRecords_whenContractNumberSearchIsLessThanOrEqualToSmallest")
        void shouldReturnAllRecords_whenContractNumberSearchIsLessThanOrEqualToSmallest() {
            testEntityManager.persist(buildEntity("DEBTOR10", 7001));
            testEntityManager.persist(buildEntity("DEBTOR10", 7002));
            testEntityManager.persist(buildEntity("DEBTOR10", 7003));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR10", 7001, PageRequest.of(0, 10));

            assertEquals(3, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnSubsetOfRecords_whenContractNumberSearchFiltersEarlierContracts")
        void shouldReturnSubsetOfRecords_whenContractNumberSearchFiltersEarlierContracts() {
            testEntityManager.persist(buildEntity("DEBTOR11", 8001));
            testEntityManager.persist(buildEntity("DEBTOR11", 8002));
            testEntityManager.persist(buildEntity("DEBTOR11", 8003));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR11", 8002, PageRequest.of(0, 10));

            assertEquals(2, result.getTotalElements());
            List<Integer> contractNumbers = result.getContent().stream()
                    .map(Conhdrl1Entity::getContractNumber)
                    .toList();
            assertTrue(contractNumbers.contains(8002));
            assertTrue(contractNumbers.contains(8003));
        }

        @Test
        @DisplayName("shouldReturnOnlyExactRecord_whenContractNumberSearchMatchesOnlyLast")
        void shouldReturnOnlyExactRecord_whenContractNumberSearchMatchesOnlyLast() {
            testEntityManager.persist(buildEntity("DEBTOR12", 9001));
            testEntityManager.persist(buildEntity("DEBTOR12", 9002));
            testEntityManager.persist(buildEntity("DEBTOR12", 9003));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR12", 9003, PageRequest.of(0, 10));

            assertEquals(1, result.getTotalElements());
            assertEquals(9003, result.getContent().get(0).getContractNumber());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenContractNumberSearchExceedsAllContracts")
        void shouldReturnEmptyPage_whenContractNumberSearchExceedsAllContracts() {
            testEntityManager.persist(buildEntity("DEBTOR13", 10001));
            testEntityManager.persist(buildEntity("DEBTOR13", 10002));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR13", 99999, PageRequest.of(0, 10));

            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenDebtorCodeDoesNotMatch")
        void shouldReturnEmptyPage_whenDebtorCodeDoesNotMatch() {
            testEntityManager.persist(buildEntity("DEBTOR14", 11001));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result =
                    repository.findByDebtorCodeAndContractNumberFrom("ZZZNOMATCH", 11001, PageRequest.of(0, 10));

            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldReturnResultsOrderedByDebtorCodeThenContractNumber")
        void shouldReturnResultsOrderedByDebtorCodeThenContractNumber() {
            // Insert out of order to verify ORDER BY
            testEntityManager.persist(buildEntity("DEBTOR15", 12003));
            testEntityManager.persist(buildEntity("DEBTOR15", 12001));
            testEntityManager.persist(buildEntity("DEBTOR15", 12002));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> result =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR15", 12001, PageRequest.of(0, 10));

            assertEquals(3, result.getTotalElements());
            List<Integer> ordered = result.getContent().stream()
                    .map(Conhdrl1Entity::getContractNumber)
                    .toList();
            assertEquals(12001, ordered.get(0));
            assertEquals(12002, ordered.get(1));
            assertEquals(12003, ordered.get(2));
        }

        @Test
        @DisplayName("shouldRespectPagination_whenMultipleContractsMatchFilter")
        void shouldRespectPagination_whenMultipleContractsMatchFilter() {
            testEntityManager.persist(buildEntity("DEBTOR16", 13001));
            testEntityManager.persist(buildEntity("DEBTOR16", 13002));
            testEntityManager.persist(buildEntity("DEBTOR16", 13003));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Conhdrl1Entity> firstPage =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR16", 13001, PageRequest.of(0, 2));
            Page<Conhdrl1Entity> secondPage =
                    repository.findByDebtorCodeAndContractNumberFrom("DEBTOR16", 13001, PageRequest.of(1, 2));

            assertEquals(3, firstPage.getTotalElements());
            assertEquals(2, firstPage.getContent().size());
            assertEquals(1, secondPage.getContent().size());
        }
    }
}
