package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for TrnhstRepository:
 *   (none — repository declares no custom methods beyond inherited JpaRepository CRUD)
 *
 * CUSTOM METHOD COUNT: 0
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.TrnhstEntity;
import com.freschesolutions.custordmng.entity.TrnhstEntityId;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class TrnhstRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private TrnhstRepository repository;

    // ---------------------------------------------------------------------------
    // Helper: build a fully-populated entity with values that fit every @Column
    // constraint (lengths, precision/scale, NOT NULL).
    //
    // Note: the 'period' (YearMonth) field is insertable=false, updatable=false —
    // it is a read-only derived view of periodRaw via the converter and must NOT
    // be set here; JPA ignores it on INSERT/UPDATE.
    // ---------------------------------------------------------------------------
    private TrnhstEntity buildEntity(
            Integer periodRaw, LocalDate transactionHistoryDate, Long transactionHistorySequence) {
        TrnhstEntity entity = new TrnhstEntity();

        // @Id fields (composite key)
        entity.setPeriodRaw(periodRaw); // YYYYMM integer
        entity.setTransactionHistoryDate(transactionHistoryDate); // XWDLDT LocalDate
        entity.setTransactionHistorySequence(transactionHistorySequence); // precision=11, scale=0

        // NOT NULL string fields — values fit declared lengths
        entity.setDebtorCode("DEBTOR001"); // length=11
        entity.setDebtorGroupCode("DG"); // length=2
        entity.setDeliveryAreaCode("DEL"); // length=3
        entity.setRepCode("R01"); // length=3
        entity.setStoreCode("STORE001"); // length=11
        entity.setProductCode("PROD001"); // length=20
        entity.setStockGroup1Code("S1"); // length=2
        entity.setStockGroup2Code("S2"); // length=2
        entity.setStockGroup3Code("S3"); // length=2
        entity.setDocumentReference("DOCREF001"); // length=15
        entity.setTransactionCode("TRN"); // length=3

        // NOT NULL numeric fields — values fit declared precision/scale
        entity.setContractNumber(1001); // precision=6, scale=0 → max 999999
        entity.setQuantity(new BigDecimal("10.50")); // precision=9, scale=2
        entity.setValue(new BigDecimal("100.00")); // precision=13, scale=2

        return entity;
    }

    // ---------------------------------------------------------------------------
    // STEP 2: Entity Persistence Smoke Test
    // Validates that the JPA mapping round-trips correctly through H2.
    // CUSTOM METHOD COUNT is 0, so this is the only @Nested class required.
    // ---------------------------------------------------------------------------
    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveEntity_whenValidEntityIsSaved")
        void shouldPersistAndRetrieveEntity_whenValidEntityIsSaved() {
            // Arrange — persist via TestEntityManager (not repository.save)
            TrnhstEntity entity = buildEntity(202601, LocalDate.of(2026, 1, 15), 1L);
            testEntityManager.persist(entity);

            // Flush to DB and clear the first-level cache to force a real DB read
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — retrieve by composite key
            TrnhstEntityId id = new TrnhstEntityId();
            id.setPeriodRaw(202601);
            id.setTransactionHistoryDate(LocalDate.of(2026, 1, 15));
            id.setTransactionHistorySequence(1L);

            TrnhstEntity found = testEntityManager.find(TrnhstEntity.class, id);

            // Assert — all mapped fields
            assertNotNull(found, "Entity must be retrievable after persist+flush+clear");

            // Key fields
            assertEquals(202601, found.getPeriodRaw());
            assertEquals(LocalDate.of(2026, 1, 15), found.getTransactionHistoryDate());
            assertEquals(1L, found.getTransactionHistorySequence());

            // Derived YearMonth read-only field — converter should produce 2026-01
            assertEquals(YearMonth.of(2026, 1), found.getPeriod());

            // Non-key string fields
            assertEquals("DEBTOR001", found.getDebtorCode());
            assertEquals("DG", found.getDebtorGroupCode());
            assertEquals("DEL", found.getDeliveryAreaCode());
            assertEquals("R01", found.getRepCode());
            assertEquals("STORE001", found.getStoreCode());
            assertEquals("PROD001", found.getProductCode());
            assertEquals("S1", found.getStockGroup1Code());
            assertEquals("S2", found.getStockGroup2Code());
            assertEquals("S3", found.getStockGroup3Code());
            assertEquals("DOCREF001", found.getDocumentReference());
            assertEquals("TRN", found.getTransactionCode());

            // Non-key numeric fields
            assertEquals(1001, found.getContractNumber());

            // BigDecimal comparisons use compareTo to avoid scale sensitivity
            assertTrue(new BigDecimal("10.50").compareTo(found.getQuantity()) == 0, "quantity should equal 10.50");
            assertTrue(new BigDecimal("100.00").compareTo(found.getValue()) == 0, "value should equal 100.00");
        }

        @Test
        @DisplayName("shouldPersistEntityWithDefaultValues_whenOnlyKeyAndNonNullFieldsAreSet")
        void shouldPersistEntityWithDefaultValues_whenOnlyKeyAndNonNullFieldsAreSet() {
            // Arrange — minimal entity; entity field declarations initialise nullable=false
            // fields to safe defaults ("", 0, BigDecimal.ZERO).
            TrnhstEntity entity = new TrnhstEntity();
            entity.setPeriodRaw(202602);
            entity.setTransactionHistoryDate(LocalDate.of(2026, 2, 1));
            entity.setTransactionHistorySequence(2L);

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            // Act
            TrnhstEntityId id = new TrnhstEntityId();
            id.setPeriodRaw(202602);
            id.setTransactionHistoryDate(LocalDate.of(2026, 2, 1));
            id.setTransactionHistorySequence(2L);

            TrnhstEntity found = testEntityManager.find(TrnhstEntity.class, id);

            // Assert — key fields
            assertNotNull(found, "Entity must be retrievable after persist+flush+clear");
            assertEquals(202602, found.getPeriodRaw());
            assertEquals(LocalDate.of(2026, 2, 1), found.getTransactionHistoryDate());
            assertEquals(2L, found.getTransactionHistorySequence());

            // Derived YearMonth from periodRaw 202602 → 2026-02
            assertEquals(YearMonth.of(2026, 2), found.getPeriod());

            // Default string values initialised in entity field declarations
            assertEquals("", found.getDebtorCode());
            assertEquals("", found.getDebtorGroupCode());
            assertEquals("", found.getDeliveryAreaCode());
            assertEquals("", found.getRepCode());
            assertEquals("", found.getStoreCode());
            assertEquals("", found.getProductCode());
            assertEquals("", found.getStockGroup1Code());
            assertEquals("", found.getStockGroup2Code());
            assertEquals("", found.getStockGroup3Code());
            assertEquals("", found.getDocumentReference());
            assertEquals("", found.getTransactionCode());

            // Default numeric values
            assertEquals(0, found.getContractNumber());
            assertTrue(BigDecimal.ZERO.compareTo(found.getQuantity()) == 0, "quantity should default to ZERO");
            assertTrue(BigDecimal.ZERO.compareTo(found.getValue()) == 0, "value should default to ZERO");
        }
    }
}
