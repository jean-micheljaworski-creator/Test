package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for CusgrpRepository:
 *   1. findAllCustomerGroups(Pageable pageable)                    [CUSTOM-JPQL]
 *   2. searchCustomerGroups(String searchFilter, Pageable pageable) [CUSTOM-JPQL]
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
import com.freschesolutions.custordmng.entity.CusgrpEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CusgrpRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private CusgrpRepository repository;

    // -------------------------------------------------------------------------
    // Helper: build a CusgrpEntity with values that fit all @Column constraints.
    //   customerGroupCode — @Column(length = 2)  → max 2 chars
    //   description       — @Column(length = 40) → max 40 chars
    // -------------------------------------------------------------------------
    private CusgrpEntity buildEntity(String code, String description) {
        CusgrpEntity entity = new CusgrpEntity();
        entity.setCustomerGroupCode(code);
        entity.setDescription(description);
        return entity;
    }

    // =========================================================================
    // EntityPersistenceTest — validates JPA mapping for CusgrpEntity
    // =========================================================================
    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveCusgrpEntity_whenMappingIsCorrect")
        void shouldPersistAndRetrieveCusgrpEntity_whenMappingIsCorrect() {
            CusgrpEntity entity = buildEntity("A1", "Alpha Group");

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            CusgrpEntity found = testEntityManager.find(CusgrpEntity.class, "A1");

            assertNotNull(found);
            assertEquals("A1", found.getCustomerGroupCode());
            assertEquals("Alpha Group", found.getDescription());
        }
    }

    // =========================================================================
    // FindAllCustomerGroupsTest — covers findAllCustomerGroups(Pageable) [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("FindAllCustomerGroupsTest")
    class FindAllCustomerGroupsTest {
        @Test
        @DisplayName("shouldReturnAllCustomerGroups_whenRecordsExist")
        void shouldReturnAllCustomerGroups_whenRecordsExist() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.persist(buildEntity("C3", "Gamma Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.findAllCustomerGroups(PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(3, result.getTotalElements());
            assertEquals(3, result.getContent().size());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenNoRecordsExist")
        void shouldReturnEmptyPage_whenNoRecordsExist() {
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.findAllCustomerGroups(PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("shouldReturnPagedResults_whenPageSizeIsSmaller")
        void shouldReturnPagedResults_whenPageSizeIsSmaller() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.persist(buildEntity("C3", "Gamma Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.findAllCustomerGroups(PageRequest.of(0, 2));

            assertNotNull(result);
            assertEquals(3, result.getTotalElements());
            assertEquals(2, result.getContent().size());
            assertEquals(2, result.getTotalPages());
        }
    }

    // =========================================================================
    // SearchCustomerGroupsTest — covers searchCustomerGroups(String, Pageable) [CUSTOM-JPQL]
    // =========================================================================
    @Nested
    @DisplayName("SearchCustomerGroupsTest")
    class SearchCustomerGroupsTest {
        @Test
        @DisplayName("shouldReturnAllGroups_whenSearchFilterIsNull")
        void shouldReturnAllGroups_whenSearchFilterIsNull() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups(null, PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnAllGroups_whenSearchFilterIsBlank")
        void shouldReturnAllGroups_whenSearchFilterIsBlank() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups("", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnMatchingGroups_whenSearchFilterMatchesCustomerGroupCode")
        void shouldReturnMatchingGroups_whenSearchFilterMatchesCustomerGroupCode() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups("A1", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("A1", result.getContent().get(0).getCustomerGroupCode());
        }

        @Test
        @DisplayName("shouldReturnMatchingGroups_whenSearchFilterMatchesDescription")
        void shouldReturnMatchingGroups_whenSearchFilterMatchesDescription() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups("Beta", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("B2", result.getContent().get(0).getCustomerGroupCode());
        }

        @Test
        @DisplayName("shouldReturnMatchingGroups_whenSearchFilterIsCaseInsensitive")
        void shouldReturnMatchingGroups_whenSearchFilterIsCaseInsensitive() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups("alpha", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(1, result.getTotalElements());
            assertEquals("A1", result.getContent().get(0).getCustomerGroupCode());
        }

        @Test
        @DisplayName("shouldReturnAllGroups_whenSearchFilterMatchesPartOfDescription")
        void shouldReturnAllGroups_whenSearchFilterMatchesPartOfDescription() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups("Group", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("shouldReturnEmptyPage_whenSearchFilterMatchesNoRecords")
        void shouldReturnEmptyPage_whenSearchFilterMatchesNoRecords() {
            testEntityManager.persist(buildEntity("A1", "Alpha Group"));
            testEntityManager.persist(buildEntity("B2", "Beta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<CusgrpEntity> result = repository.searchCustomerGroups("ZZ", PageRequest.of(0, 10));

            assertNotNull(result);
            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }
    }

    // =========================================================================
    // Step 3 — Completeness check
    // @Nested classes (excluding EntityPersistenceTest): 2
    //   1. FindAllCustomerGroupsTest  → findAllCustomerGroups  [CUSTOM-JPQL]
    //   2. SearchCustomerGroupsTest   → searchCustomerGroups   [CUSTOM-JPQL]
    // Matches CUSTOM METHOD COUNT: 2 ✓
    // =========================================================================
}
