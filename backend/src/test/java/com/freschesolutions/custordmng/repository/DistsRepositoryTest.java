package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for DistsRepository:
 *   1. findAllDistributors(Pageable pageable)                        [CUSTOM-JPQL]
 *   2. searchDistributors(String searchFilter, Pageable pageable)    [CUSTOM-JPQL]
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

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.DistsEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class DistsRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private DistsRepository repository;

    // -------------------------------------------------------------------------
    // Helper
    // -------------------------------------------------------------------------

    private DistsEntity buildEntity(String distributionCode, String description) {
        DistsEntity entity = new DistsEntity();
        entity.setDistributionCode(distributionCode);
        entity.setDescription(description);
        return entity;
    }

    // -------------------------------------------------------------------------
    // 1. Entity persistence smoke test
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveDistsEntity_whenMappingIsCorrect")
        void shouldPersistAndRetrieveDistsEntity_whenMappingIsCorrect() {
            DistsEntity entity = buildEntity("A1", "Alpha Distributor");
            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            DistsEntity found = testEntityManager.find(DistsEntity.class, "A1");

            assertNotNull(found);
            assertEquals("A1", found.getDistributionCode());
            assertEquals("Alpha Distributor", found.getDescription());
        }
    }

    // -------------------------------------------------------------------------
    // 2. findAllDistributors
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("FindAllDistributorsTest")
    class FindAllDistributorsTest {
        @Test
        @DisplayName("shouldReturnAllDistributors_whenMultipleRecordsExist")
        void shouldReturnAllDistributors_whenMultipleRecordsExist() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.findAllDistributors(PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenNoRecordsExist")
        void shouldReturnEmptyPage_whenNoRecordsExist() {
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.findAllDistributors(PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldRespectPagination_whenPageSizeIsOne")
        void shouldRespectPagination_whenPageSizeIsOne() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.persist(buildEntity("C3", "Gamma Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> firstPage = repository.findAllDistributors(PageRequest.of(0, 1));
            Page<DistsEntity> secondPage = repository.findAllDistributors(PageRequest.of(1, 1));

            assertEquals(3, firstPage.getTotalElements());
            assertEquals(1, firstPage.getContent().size());
            assertEquals(1, secondPage.getContent().size());
        }
    }

    // -------------------------------------------------------------------------
    // 3. searchDistributors
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("SearchDistributorsTest")
    class SearchDistributorsTest {
        @Test
        @DisplayName("shouldReturnMatchingResults_whenSearchFilterMatchesDistributionCode")
        void shouldReturnMatchingResults_whenSearchFilterMatchesDistributionCode() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors("A1", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("A1", result.getContent().get(0).getDistributionCode());
        }

        @Test
        @DisplayName("shouldReturnMatchingResults_whenSearchFilterMatchesDescription")
        void shouldReturnMatchingResults_whenSearchFilterMatchesDescription() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors("Beta", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("B2", result.getContent().get(0).getDistributionCode());
        }

        @Test
        @DisplayName("shouldReturnMatchingResults_caseInsensitive_whenSearchFilterUsesLowerCase")
        void shouldReturnMatchingResults_caseInsensitive_whenSearchFilterUsesLowerCase() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors("alpha", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("A1", result.getContent().get(0).getDistributionCode());
        }

        @Test
        @DisplayName("shouldReturnAllDistributors_whenSearchFilterIsNull")
        void shouldReturnAllDistributors_whenSearchFilterIsNull() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors(null, PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnAllDistributors_whenSearchFilterIsBlank")
        void shouldReturnAllDistributors_whenSearchFilterIsBlank() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors("", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenSearchFilterMatchesNoRecords")
        void shouldReturnEmptyPage_whenSearchFilterMatchesNoRecords() {
            testEntityManager.persist(buildEntity("A1", "Alpha Distributor"));
            testEntityManager.persist(buildEntity("B2", "Beta Distributor"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors("ZZZZ", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldReturnMultipleMatches_whenSearchFilterMatchesBothFields")
        void shouldReturnMultipleMatches_whenSearchFilterMatchesBothFields() {
            testEntityManager.persist(buildEntity("D1", "Distributor One"));
            testEntityManager.persist(buildEntity("D2", "Distributor Two"));
            testEntityManager.persist(buildEntity("X9", "Unrelated Entity"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<DistsEntity> result = repository.searchDistributors("Distributor", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }
    }
}
