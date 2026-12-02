package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for SlmenRepository:
 *   1. findAllSalespersons(Pageable pageable)                      [CUSTOM-JPQL]
 *   2. searchSalespersons(String searchFilter, Pageable pageable)  [CUSTOM-JPQL]
 *
 * CUSTOM METHOD COUNT: 2
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
import org.springframework.data.domain.Pageable;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class SlmenRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private SlmenRepository repository;

    // ---------------------------------------------------------------------------
    // Helper: build a SlmenEntity with values that fit every @Column constraint.
    //   personId — @Column(length = 3, nullable = false) → max 3 chars
    //   fullName — @Column(length = 34, nullable = false) → max 34 chars
    // ---------------------------------------------------------------------------
    private SlmenEntity buildEntity(String personId, String fullName) {
        SlmenEntity entity = new SlmenEntity();
        entity.setPersonId(personId);
        entity.setFullName(fullName);
        return entity;
    }

    // ---------------------------------------------------------------------------
    // STEP 2 — Entity Persistence Smoke Test
    // Validates that the JPA mapping round-trips correctly through H2.
    // ---------------------------------------------------------------------------
    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveEntity_whenValidEntityIsSaved")
        void shouldPersistAndRetrieveEntity_whenValidEntityIsSaved() {
            // Arrange — persist via TestEntityManager (not repository.save)
            SlmenEntity entity = buildEntity("S01", "Alice Smith");
            testEntityManager.persist(entity);

            // Flush to DB and clear the first-level cache to force a real DB read
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — retrieve by primary key (personId is the @Id)
            SlmenEntity found = testEntityManager.find(SlmenEntity.class, "S01");

            // Assert — key fields round-trip correctly
            assertNotNull(found, "Entity must be retrievable after persist+flush+clear");
            assertEquals("S01", found.getPersonId());
            assertEquals("Alice Smith", found.getFullName());
        }

        @Test
        @DisplayName("shouldPersistEntityWithDefaultFullName_whenFullNameIsEmpty")
        void shouldPersistEntityWithDefaultFullName_whenFullNameIsEmpty() {
            // Arrange — entity uses the entity-level default for fullName ("")
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("S02");
            // fullName defaults to "" per entity field declaration

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            // Act
            SlmenEntity found = testEntityManager.find(SlmenEntity.class, "S02");

            // Assert
            assertNotNull(found, "Entity must be retrievable after persist+flush+clear");
            assertEquals("S02", found.getPersonId());
            assertEquals("", found.getFullName());
        }
    }

    // ---------------------------------------------------------------------------
    // STEP 2 — Custom method: findAllSalespersons(Pageable)
    // ---------------------------------------------------------------------------
    @Nested
    @DisplayName("FindAllSalespersonsTest")
    class FindAllSalespersonsTest {
        @Test
        @DisplayName("shouldReturnAllSalespersons_whenRecordsExist")
        void shouldReturnAllSalespersons_whenRecordsExist() {
            // Arrange
            testEntityManager.persist(buildEntity("A01", "John Adams"));
            testEntityManager.persist(buildEntity("A02", "Jane Baker"));
            testEntityManager.persist(buildEntity("A03", "Bob Clark"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.findAllSalespersons(pageable);

            // Assert
            assertNotNull(result, "Result page must not be null");
            assertEquals(3, result.getTotalElements(), "All three persisted salespersons must be returned");
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenNoRecordsExist")
        void shouldReturnEmptyPage_whenNoRecordsExist() {
            // No data inserted

            // Act
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.findAllSalespersons(pageable);

            // Assert
            assertNotNull(result, "Result page must not be null");
            assertEquals(0, result.getTotalElements(), "No records should be returned when table is empty");
            assertTrue(result.getContent().isEmpty(), "Content list must be empty");
        }

        @Test
        @DisplayName("shouldRespectPagination_whenMultipleRecordsExist")
        void shouldRespectPagination_whenMultipleRecordsExist() {
            // Arrange — insert 3 records, page size 2
            testEntityManager.persist(buildEntity("B01", "Alice Anderson"));
            testEntityManager.persist(buildEntity("B02", "Brian Brooks"));
            testEntityManager.persist(buildEntity("B03", "Carol Collins"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — first page of size 2
            Pageable pageable = PageRequest.of(0, 2);
            Page<SlmenEntity> result = repository.findAllSalespersons(pageable);

            // Assert
            assertNotNull(result);
            assertEquals(3, result.getTotalElements(), "Total elements must reflect all records");
            assertEquals(2, result.getContent().size(), "Page content must be limited to page size");
            assertEquals(2, result.getTotalPages(), "There must be 2 pages for 3 records with page size 2");
        }
    }

    // ---------------------------------------------------------------------------
    // STEP 2 — Custom method: searchSalespersons(String searchFilter, Pageable)
    // ---------------------------------------------------------------------------
    @Nested
    @DisplayName("SearchSalespersonsTest")
    class SearchSalespersonsTest {
        @Test
        @DisplayName("shouldReturnAllSalespersons_whenSearchFilterIsNull")
        void shouldReturnAllSalespersons_whenSearchFilterIsNull() {
            // Arrange
            testEntityManager.persist(buildEntity("C01", "David Davis"));
            testEntityManager.persist(buildEntity("C02", "Eva Evans"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — null searchFilter → returns all
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons(null, pageable);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.getTotalElements(), "All salespersons must be returned when filter is null");
        }

        @Test
        @DisplayName("shouldReturnAllSalespersons_whenSearchFilterIsBlank")
        void shouldReturnAllSalespersons_whenSearchFilterIsBlank() {
            // Arrange
            testEntityManager.persist(buildEntity("D01", "Frank Foster"));
            testEntityManager.persist(buildEntity("D02", "Grace Green"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — blank searchFilter → returns all
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons("", pageable);

            // Assert
            assertNotNull(result);
            assertEquals(2, result.getTotalElements(), "All salespersons must be returned when filter is blank");
        }

        @Test
        @DisplayName("shouldReturnMatchingSalespersons_whenSearchFilterMatchesPersonId")
        void shouldReturnMatchingSalespersons_whenSearchFilterMatchesPersonId() {
            // Arrange
            testEntityManager.persist(buildEntity("E01", "Henry Hall"));
            testEntityManager.persist(buildEntity("E02", "Iris Ingram"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — filter matches personId "E01"
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons("E01", pageable);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getTotalElements(), "Only the matching salesperson must be returned");
            assertEquals("E01", result.getContent().get(0).getPersonId());
        }

        @Test
        @DisplayName("shouldReturnMatchingSalespersons_whenSearchFilterMatchesFullName")
        void shouldReturnMatchingSalespersons_whenSearchFilterMatchesFullName() {
            // Arrange
            testEntityManager.persist(buildEntity("F01", "Jack Johnson"));
            testEntityManager.persist(buildEntity("F02", "Karen King"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — filter matches part of fullName "Johnson"
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons("Johnson", pageable);

            // Assert
            assertNotNull(result);
            assertEquals(
                    1,
                    result.getTotalElements(),
                    "Only the salesperson whose fullName contains the filter must be returned");
            assertEquals("F01", result.getContent().get(0).getPersonId());
        }

        @Test
        @DisplayName("shouldBeCaseInsensitive_whenSearchFilterUsesLowercase")
        void shouldBeCaseInsensitive_whenSearchFilterUsesLowercase() {
            // Arrange
            testEntityManager.persist(buildEntity("G01", "Larry Lane"));
            testEntityManager.persist(buildEntity("G02", "Mary Mills"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — lowercase filter should still match (UPPER applied in query)
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons("lane", pageable);

            // Assert
            assertNotNull(result);
            assertEquals(1, result.getTotalElements(), "Search must be case-insensitive");
            assertEquals("G01", result.getContent().get(0).getPersonId());
        }

        @Test
        @DisplayName("shouldReturnEmpty_whenSearchFilterMatchesNothing")
        void shouldReturnEmpty_whenSearchFilterMatchesNothing() {
            // Arrange
            testEntityManager.persist(buildEntity("H01", "Nancy Nash"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — filter that matches nothing
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons("ZZZNOMATCH", pageable);

            // Assert
            assertNotNull(result);
            assertEquals(0, result.getTotalElements(), "No salespersons must be returned when filter matches nothing");
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldReturnMultipleMatches_whenSearchFilterMatchesSeveralRecords")
        void shouldReturnMultipleMatches_whenSearchFilterMatchesSeveralRecords() {
            // Arrange — both share "Ol" in their name
            testEntityManager.persist(buildEntity("I01", "Oliver Owen"));
            testEntityManager.persist(buildEntity("I02", "Olivia Page"));
            testEntityManager.persist(buildEntity("I03", "Peter Quinn"));
            testEntityManager.flush();
            testEntityManager.clear();

            // Act — "Oli" should match both "Oliver" and "Olivia"
            Pageable pageable = PageRequest.of(0, 10);
            Page<SlmenEntity> result = repository.searchSalespersons("Oli", pageable);

            // Assert
            assertNotNull(result);
            assertEquals(
                    2, result.getTotalElements(), "Both salespersons whose fullName contains 'Oli' must be returned");
        }
    }
}
