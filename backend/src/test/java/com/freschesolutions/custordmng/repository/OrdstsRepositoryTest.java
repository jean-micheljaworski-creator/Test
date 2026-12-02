package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for OrdstsRepository:
 *   (none — repository declares no custom methods beyond inherited JpaRepository CRUD)
 *
 * CUSTOM METHOD COUNT: 0
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.OrdstsEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class OrdstsRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private OrdstsRepository repository;

    // ---------------------------------------------------------------------------
    // Helper: build a fully-populated entity with values that fit every @Column
    // constraint (lengths, NOT NULL).
    //   statusCode  — @Column(length = 2, nullable = false)  → max 2 chars
    //   description — @Column(length = 20, nullable = false) → max 20 chars
    // ---------------------------------------------------------------------------
    private OrdstsEntity buildEntity(String statusCode, String description) {
        OrdstsEntity entity = new OrdstsEntity();
        entity.setStatusCode(statusCode);
        entity.setDescription(description);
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
            OrdstsEntity entity = buildEntity("AC", "Active");
            testEntityManager.persist(entity);

            // Flush to DB and clear the first-level cache to force a real DB read
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — retrieve by primary key (statusCode is the @Id)
            OrdstsEntity found = testEntityManager.find(OrdstsEntity.class, "AC");

            // Assert — key fields round-trip correctly
            assertNotNull(found, "Entity must be retrievable after persist+flush+clear");
            assertEquals("AC", found.getStatusCode());
            assertEquals("Active", found.getDescription());
        }

        @Test
        @DisplayName("shouldPersistEntityWithDefaultDescription_whenDescriptionIsEmpty")
        void shouldPersistEntityWithDefaultDescription_whenDescriptionIsEmpty() {
            // Arrange — entity uses the entity-level default for description ("")
            OrdstsEntity entity = new OrdstsEntity();
            entity.setStatusCode("IN");
            // description defaults to "" per entity field declaration

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            // Act
            OrdstsEntity found = testEntityManager.find(OrdstsEntity.class, "IN");

            // Assert
            assertNotNull(found, "Entity must be retrievable after persist+flush+clear");
            assertEquals("IN", found.getStatusCode());
            assertEquals("", found.getDescription());
        }
    }
}
