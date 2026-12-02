package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for ConhdrRepository:
 *   1. findByContractNumberForUpdate(Integer contractNumber)  [CUSTOM-JPQL]
 *   2. existsByContractNumber(Integer contractNumber)         [CUSTOM-JPQL]
 *
 * CUSTOM METHOD COUNT: 2
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.ConhdrEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ConhdrRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private ConhdrRepository repository;

    // ---------------------------------------------------------------------------
    // Helper — creates a minimal, constraint-safe ConhdrEntity.
    //
    // Field constraints (from @Column):
    //   contractNumber  — @Id, precision=6, scale=0 → max 999999 (Integer)
    //   debtorCode      — length=11, default=""
    //   customerReference — length=20, default=""
    //   contractDate    — LocalDate, NOT NULL — no entity default; must be set explicitly
    //   status          — length=2, default=""
    //   repCode         — length=3, default=""
    //   contractValue   — precision=13, scale=2 → max integer digits=11, default=BigDecimal.ZERO
    //   addressLine1..4 — length=40, default=""
    //   postCode        — length=10, default=""
    //   country         — length=3, default=""
    // ---------------------------------------------------------------------------
    private ConhdrEntity buildEntity(Integer contractNumber) {
        ConhdrEntity e = new ConhdrEntity();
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
        @DisplayName("shouldPersistAndRetrieveConhdrEntity_whenAllFieldsAreSet")
        void shouldPersistAndRetrieveConhdrEntity_whenAllFieldsAreSet() {
            ConhdrEntity entity = new ConhdrEntity();
            entity.setContractNumber(100001); // precision=6 ✓
            entity.setDebtorCode("DEBTOR01"); // length=11 ✓ (8 chars)
            entity.setCustomerReference("REF-SMOKE-001"); // length=20 ✓ (13 chars)
            entity.setContractDate(LocalDate.of(2024, 3, 15));
            entity.setStatus("AC"); // length=2 ✓
            entity.setRepCode("R01"); // length=3 ✓
            entity.setContractValue(new BigDecimal("12500.50")); // precision=13, scale=2 ✓
            entity.setAddressLine1("123 Main Street"); // length=40 ✓
            entity.setAddressLine2("Suite 4"); // length=40 ✓
            entity.setAddressLine3("District"); // length=40 ✓
            entity.setAddressLine4("Region"); // length=40 ✓
            entity.setPostCode("12345"); // length=10 ✓
            entity.setCountry("ZAF"); // length=3 ✓

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            ConhdrEntity found = testEntityManager.find(ConhdrEntity.class, 100001);

            assertNotNull(found);
            assertEquals(100001, found.getContractNumber());
            assertEquals("DEBTOR01", found.getDebtorCode());
            assertEquals("REF-SMOKE-001", found.getCustomerReference());
            assertEquals(LocalDate.of(2024, 3, 15), found.getContractDate());
            assertEquals("AC", found.getStatus());
            assertEquals("R01", found.getRepCode());
            assertTrue(new BigDecimal("12500.50").compareTo(found.getContractValue()) == 0);
            assertEquals("123 Main Street", found.getAddressLine1());
            assertEquals("12345", found.getPostCode());
            assertEquals("ZAF", found.getCountry());
        }
    }

    // =========================================================================
    // 2. FindByContractNumberForUpdateTest  [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("FindByContractNumberForUpdateTest")
    class FindByContractNumberForUpdateTest {
        @Test
        @Transactional
        @DisplayName("shouldReturnEntity_whenContractNumberExists")
        void shouldReturnEntity_whenContractNumberExists() {
            testEntityManager.persist(buildEntity(200001));
            testEntityManager.flush();
            testEntityManager.clear();

            Optional<ConhdrEntity> result = repository.findByContractNumberForUpdate(200001);

            assertTrue(result.isPresent());
            assertEquals(200001, result.get().getContractNumber());
        }

        @Test
        @Transactional
        @DisplayName("shouldReturnEmpty_whenContractNumberDoesNotExist")
        void shouldReturnEmpty_whenContractNumberDoesNotExist() {
            testEntityManager.persist(buildEntity(200002));
            testEntityManager.flush();
            testEntityManager.clear();

            Optional<ConhdrEntity> result = repository.findByContractNumberForUpdate(999999);

            assertFalse(result.isPresent());
        }

        @Test
        @Transactional
        @DisplayName("shouldReturnCorrectEntity_whenMultipleContractsExist")
        void shouldReturnCorrectEntity_whenMultipleContractsExist() {
            ConhdrEntity first = buildEntity(200003);
            first.setDebtorCode("CUST01");
            ConhdrEntity second = buildEntity(200004);
            second.setDebtorCode("CUST02");

            testEntityManager.persist(first);
            testEntityManager.persist(second);
            testEntityManager.flush();
            testEntityManager.clear();

            Optional<ConhdrEntity> result = repository.findByContractNumberForUpdate(200003);

            assertTrue(result.isPresent());
            assertEquals(200003, result.get().getContractNumber());
            assertEquals("CUST01", result.get().getDebtorCode());
        }
    }

    // =========================================================================
    // 3. ExistsByContractNumberTest  [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("ExistsByContractNumberTest")
    class ExistsByContractNumberTest {
        @Test
        @DisplayName("shouldReturnTrue_whenContractNumberExists")
        void shouldReturnTrue_whenContractNumberExists() {
            testEntityManager.persist(buildEntity(300001));
            testEntityManager.flush();
            testEntityManager.clear();

            boolean exists = repository.existsByContractNumber(300001);

            assertTrue(exists);
        }

        @Test
        @DisplayName("shouldReturnFalse_whenContractNumberDoesNotExist")
        void shouldReturnFalse_whenContractNumberDoesNotExist() {
            testEntityManager.persist(buildEntity(300002));
            testEntityManager.flush();
            testEntityManager.clear();

            boolean exists = repository.existsByContractNumber(999998);

            assertFalse(exists);
        }

        @Test
        @DisplayName("shouldReturnTrue_whenOneOfMultipleContractNumbersMatches")
        void shouldReturnTrue_whenOneOfMultipleContractNumbersMatches() {
            testEntityManager.persist(buildEntity(300003));
            testEntityManager.persist(buildEntity(300004));
            testEntityManager.persist(buildEntity(300005));
            testEntityManager.flush();
            testEntityManager.clear();

            assertTrue(repository.existsByContractNumber(300003));
            assertTrue(repository.existsByContractNumber(300004));
            assertTrue(repository.existsByContractNumber(300005));
            assertFalse(repository.existsByContractNumber(300099));
        }
    }
}
