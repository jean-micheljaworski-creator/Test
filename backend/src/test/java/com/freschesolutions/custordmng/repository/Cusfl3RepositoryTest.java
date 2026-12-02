package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for Cusfl3Repository:
 *   1. searchProspectCustomers(String searchFilter, Pageable pageable)  [CUSTOM-JPQL]
 *
 * CUSTOM METHOD COUNT: 1
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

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
import org.springframework.data.domain.Sort;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.Cusfl3Entity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class Cusfl3RepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private Cusfl3Repository repository;

    /**
     * Builds a minimal valid Cusfl3Entity. All String fields default to "" via the entity
     * constructor; date fields default to null and the converter writes integer 0 for
     * nullable=false columns, which H2 accepts as a valid non-null integer.
     */
    private Cusfl3Entity buildEntity(int customerNumber, String companyName) {
        Cusfl3Entity entity = new Cusfl3Entity();
        entity.setCustomerNumber(customerNumber);
        entity.setCompanyName(companyName);
        return entity;
    }

    // -------------------------------------------------------------------------
    // Step 1 — Entity Persistence Smoke Test
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("Entity Persistence Smoke Test")
    class EntityPersistenceTest {
        @Test
        @DisplayName("should persist and retrieve a Cusfl3Entity with all mapped fields intact")
        void shouldPersistAndRetrieveEntity() {
            // String lengths: CNAME=34, DSDCDE=2, STATUS=1, TELNO=17, EXTN=6,
            //   USERNM=34, SALUT=34, JTITLE=34, FAXNO=15, EMAIL=40, WEBSIT=40,
            //   ADD1-4=34, CNTRY=25, PSCD=8, CMMNT1-3=40, DOCRCD/DOC2-6=3,
            //   OLDMCH=2, PRPCDE=2, LSLCDE=2, PREFIX=5, SPREQ=40, RISC=1,
            //   ALTTEL/ALTTL2=17, SINIT=3, VERYFD=1, VINIT=3, CRTNAM/UPDNAM=10
            // Integer precision/scale: CUSNO=5/0 (max 99999), LLETSQ=3/0 (max 999), ORG=5/0
            // Date fields: IntegerYYMMDDToLocalDateConverter — YYMMDD format (6-digit integer)

            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(10001);
            entity.setCompanyName("Acme Corporation");
            entity.setDistributorCode("DC");
            entity.setStatus("A");
            entity.setPhoneNumber("01234567890");
            entity.setPhoneExtension("EXT01");
            entity.setContactName("John Smith");
            entity.setSalutation("Mr");
            entity.setJobTitle("Manager");
            entity.setFaxNumber("01234567891");
            entity.setEmailAddress("john@acme.com");
            entity.setWebsite("www.acme.com");
            entity.setAddressLine1("1 Main Street");
            entity.setAddressLine2("Suite 100");
            entity.setAddressLine3("Springfield");
            entity.setAddressLine4("County");
            entity.setCountry("United Kingdom");
            entity.setPostCode("AB12 3CD");
            entity.setCommentLine1("Comment line one");
            entity.setCommentLine2("Comment line two");
            entity.setCommentLine3("Comment line three");
            entity.setDocumentSent("DOC");
            entity.setLiteratureSent2("LT2");
            entity.setLiteratureSent3("LT3");
            entity.setLiteratureSent4("LT4");
            entity.setLiteratureSent5("LT5");
            entity.setLiteratureSent6("LT6");
            entity.setMachineName("M1");
            entity.setProductCode("PC");
            entity.setOriginalListCode("LC");
            entity.setDocumentPrefix("PRF1");
            entity.setLastLetterNumber(5);
            entity.setSpecialRequirements("None");
            entity.setCiscRiscIndicator("R");
            entity.setAlternatePhoneNumber1("01111111111");
            entity.setAlternatePhoneNumber2("02222222222");
            entity.setSalespersonInitials("JDS");
            entity.setVerified("Y");
            entity.setVerifiedBy("ADM");
            // YYMMDD: 2023-01-15 → 230115, 2023-06-20 → 230620, 2022-03-10 → 220310
            entity.setLastContactDate(LocalDate.of(2023, 1, 15));
            entity.setNextContactDate(LocalDate.of(2023, 6, 20));
            entity.setVerificationDate(LocalDate.of(2022, 3, 10));
            entity.setCreatedBy("CREATEUSR");
            entity.setCreatedDate(LocalDate.of(2021, 5, 1));
            entity.setModifiedBy("MODIFYUSR");
            entity.setModifiedDate(LocalDate.of(2023, 7, 4));
            entity.setOrganisation(100);

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            Cusfl3Entity found = testEntityManager.find(Cusfl3Entity.class, 10001);

            assertNotNull(found);
            assertEquals(10001, found.getCustomerNumber());
            assertEquals("Acme Corporation", found.getCompanyName());
            assertEquals("DC", found.getDistributorCode());
            assertEquals("A", found.getStatus());
            assertEquals("01234567890", found.getPhoneNumber());
            assertEquals("EXT01", found.getPhoneExtension());
            assertEquals("John Smith", found.getContactName());
            assertEquals("Mr", found.getSalutation());
            assertEquals("Manager", found.getJobTitle());
            assertEquals("01234567891", found.getFaxNumber());
            assertEquals("john@acme.com", found.getEmailAddress());
            assertEquals("www.acme.com", found.getWebsite());
            assertEquals("1 Main Street", found.getAddressLine1());
            assertEquals("AB12 3CD", found.getPostCode());
            assertEquals("United Kingdom", found.getCountry());
            assertEquals(5, found.getLastLetterNumber());
            assertEquals("R", found.getCiscRiscIndicator());
            assertEquals("JDS", found.getSalespersonInitials());
            assertEquals("Y", found.getVerified());
            assertEquals("ADM", found.getVerifiedBy());
            assertEquals(LocalDate.of(2023, 1, 15), found.getLastContactDate());
            assertEquals(LocalDate.of(2023, 6, 20), found.getNextContactDate());
            assertEquals(LocalDate.of(2022, 3, 10), found.getVerificationDate());
            assertEquals(LocalDate.of(2021, 5, 1), found.getCreatedDate());
            assertEquals(LocalDate.of(2023, 7, 4), found.getModifiedDate());
            assertEquals("CREATEUSR", found.getCreatedBy());
            assertEquals("MODIFYUSR", found.getModifiedBy());
            assertEquals(100, found.getOrganisation());
        }
    }

    // -------------------------------------------------------------------------
    // Step 2 — Custom Method Tests (CUSTOM METHOD COUNT: 1)
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("searchProspectCustomers")
    class SearchProspectCustomersTest {
        private final PageRequest PAGE =
                PageRequest.of(0, 10, Sort.by("customerNumber").ascending());

        @Test
        @DisplayName("should return all records when searchFilter is null")
        void shouldReturnAllRecords_whenSearchFilterIsNull() {
            testEntityManager.persist(buildEntity(1, "Alpha Corp"));
            testEntityManager.persist(buildEntity(2, "Beta Ltd"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers(null, PAGE);

            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("should return all records when searchFilter is blank")
        void shouldReturnAllRecords_whenSearchFilterIsBlank() {
            testEntityManager.persist(buildEntity(3, "Gamma Inc"));
            testEntityManager.persist(buildEntity(4, "Delta Co"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers("", PAGE);

            assertEquals(2, result.getTotalElements());
        }

        @Test
        @DisplayName("should return matching record when searchFilter matches company name case-insensitively")
        void shouldReturnMatchingRecord_whenSearchFilterMatchesCompanyNameCaseInsensitive() {
            testEntityManager.persist(buildEntity(5, "Omega Solutions"));
            testEntityManager.persist(buildEntity(6, "Sigma Consulting"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers("omega", PAGE);

            assertEquals(1, result.getTotalElements());
            assertEquals("Omega Solutions", result.getContent().get(0).getCompanyName());
        }

        @Test
        @DisplayName(
                "should return matching record when searchFilter matches partial company name with uppercase filter")
        void shouldReturnMatchingRecord_whenSearchFilterMatchesPartialCompanyName() {
            testEntityManager.persist(buildEntity(7, "Kappa Systems"));
            testEntityManager.persist(buildEntity(8, "Lambda Networks"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers("SYSTEMS", PAGE);

            assertEquals(1, result.getTotalElements());
            assertEquals("Kappa Systems", result.getContent().get(0).getCompanyName());
        }

        @Test
        @DisplayName("should return matching record when searchFilter matches customer number digits")
        void shouldReturnMatchingRecord_whenSearchFilterMatchesCustomerNumber() {
            testEntityManager.persist(buildEntity(99901, "Eta Corp"));
            testEntityManager.persist(buildEntity(99902, "Theta Inc"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers("99901", PAGE);

            assertEquals(1, result.getTotalElements());
            assertEquals(99901, result.getContent().get(0).getCustomerNumber());
        }

        @Test
        @DisplayName("should return empty page when searchFilter matches neither company name nor customer number")
        void shouldReturnEmptyPage_whenSearchFilterMatchesNothing() {
            testEntityManager.persist(buildEntity(20001, "Zeta Group"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers("XYZZY", PAGE);

            assertEquals(0, result.getTotalElements());
            assertTrue(result.getContent().isEmpty());
        }

        @Test
        @DisplayName("should return results ordered by customer number ascending when searchFilter is null")
        void shouldReturnResultsOrderedByCustomerNumberAscending_whenSearchFilterIsNull() {
            testEntityManager.persist(buildEntity(30003, "Iota Ltd"));
            testEntityManager.persist(buildEntity(30001, "Mu Corp"));
            testEntityManager.persist(buildEntity(30002, "Nu Inc"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers(null, PAGE);

            assertEquals(3, result.getTotalElements());
            assertEquals(30001, result.getContent().get(0).getCustomerNumber());
            assertEquals(30002, result.getContent().get(1).getCustomerNumber());
            assertEquals(30003, result.getContent().get(2).getCustomerNumber());
        }

        @Test
        @DisplayName("should return both records when searchFilter matches substring shared by two company names")
        void shouldReturnBothRecords_whenSearchFilterMatchesMultipleCompanyNames() {
            testEntityManager.persist(buildEntity(40001, "Global Tech A"));
            testEntityManager.persist(buildEntity(40002, "Global Tech B"));
            testEntityManager.persist(buildEntity(40003, "Local Services"));
            testEntityManager.flush();
            testEntityManager.clear();

            Page<Cusfl3Entity> result = repository.searchProspectCustomers("Global", PAGE);

            assertEquals(2, result.getTotalElements());
        }
    }

    // -------------------------------------------------------------------------
    // Step 3 — Verification: 1 @Nested class (excluding EntityPersistenceTest)
    //           equals CUSTOM METHOD COUNT: 1  ✓
    // -------------------------------------------------------------------------
}
