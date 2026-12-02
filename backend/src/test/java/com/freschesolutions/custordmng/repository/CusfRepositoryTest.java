package com.freschesolutions.custordmng.repository;

/*
 * Method inventory for CusfRepository:
 *   (none — no custom methods declared beyond JpaRepository)
 *
 * CUSTOM METHOD COUNT: 0
 */

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.freschesolutions.custordmng.config.TestJpaConfig;
import com.freschesolutions.custordmng.entity.CusfEntity;

@DataJpaTest
@Import(TestJpaConfig.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CusfRepositoryTest {
    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private CusfRepository repository;

    // -----------------------------------------------------------------------
    // Helper: build a fully-populated, constraint-safe CusfEntity
    // -----------------------------------------------------------------------
    private CusfEntity buildEntity(int customerNumber) {
        CusfEntity entity = new CusfEntity();
        // @Column(precision = 5, scale = 0) — max 99999
        entity.setCustomerNumber(customerNumber);
        // @Column(length = 34)
        entity.setCompanyName("Test Company Ltd");
        // @Column(length = 2)
        entity.setDistributorCode("DC");
        // @Column(length = 1)
        entity.setStatus("A");
        // @Column(length = 17)
        entity.setPhoneNumber("01234567890");
        // @Column(length = 6)
        entity.setPhoneExtension("123");
        // LocalDate — IntegerYYMMDDToLocalDateConverter (YYMMDD) → 240315
        entity.setLastContactDate(LocalDate.of(2024, 3, 15));
        // LocalDate — IntegerYYMMDDToLocalDateConverter (YYMMDD) → 240615
        entity.setNextContactDate(LocalDate.of(2024, 6, 15));
        // @Column(length = 34)
        entity.setContactName("John Doe");
        // @Column(length = 34)
        entity.setSalutation("Mr");
        // @Column(length = 34)
        entity.setJobTitle("Manager");
        // @Column(length = 15)
        entity.setFaxNumber("01234567891");
        // @Column(length = 40)
        entity.setEmailAddress("john@example.com");
        // @Column(length = 40)
        entity.setWebsite("www.example.com");
        // @Column(length = 34)
        entity.setAddressLine1("123 Test Street");
        // @Column(length = 34)
        entity.setAddressLine2("Test Area");
        // @Column(length = 34)
        entity.setAddressLine3("Test City");
        // @Column(length = 34)
        entity.setAddressLine4("Test Region");
        // @Column(length = 25)
        entity.setCountry("United Kingdom");
        // @Column(length = 8)
        entity.setPostCode("AB1 2CD");
        // @Column(length = 40)
        entity.setCommentLine1("Comment one");
        // @Column(length = 40)
        entity.setCommentLine2("Comment two");
        // @Column(length = 40)
        entity.setCommentLine3("Comment three");
        // @Column(length = 3)
        entity.setDocumentSent("DOC");
        // @Column(length = 3)
        entity.setLiteratureSent2("L2");
        // @Column(length = 3)
        entity.setLiteratureSent3("L3");
        // @Column(length = 3)
        entity.setLiteratureSent4("L4");
        // @Column(length = 3)
        entity.setLiteratureSent5("L5");
        // @Column(length = 3)
        entity.setLiteratureSent6("L6");
        // @Column(length = 2)
        entity.setMachineName("MC");
        // @Column(length = 2)
        entity.setProductCode("PC");
        // @Column(length = 2)
        entity.setOriginalListCode("LC");
        // @Column(length = 5)
        entity.setDocumentPrefix("PRE");
        // @Column(precision = 3, scale = 0) — max 999
        entity.setLastLetterNumber(1);
        // @Column(length = 40)
        entity.setSpecialRequirements("Special req");
        // @Column(length = 1)
        entity.setCiscRiscIndicator("C");
        // @Column(length = 17)
        entity.setAlternatePhoneNumber1("09876543210");
        // @Column(length = 17)
        entity.setAlternatePhoneNumber2("09876543211");
        // @Column(length = 3)
        entity.setSalespersonInitials("JDE");
        // @Column(length = 1)
        entity.setVerified("Y");
        // @Column(length = 3)
        entity.setVerifiedBy("JDE");
        // LocalDate — IntegerYYMMDDToLocalDateConverter (YYMMDD) → 240101
        entity.setVerificationDate(LocalDate.of(2024, 1, 1));
        // @Column(length = 10)
        entity.setCreatedBy("JDOE");
        // LocalDate — IntegerYYMMDDToLocalDateConverter (YYMMDD) → 230601
        entity.setCreatedDate(LocalDate.of(2023, 6, 1));
        // @Column(length = 10)
        entity.setModifiedBy("JDOE");
        // LocalDate — IntegerYYMMDDToLocalDateConverter (YYMMDD) → 240301
        entity.setModifiedDate(LocalDate.of(2024, 3, 1));
        // @Column(precision = 5, scale = 0)
        entity.setOrganisation(1);
        return entity;
    }

    // -----------------------------------------------------------------------
    // STEP 3 verification: 0 @Nested classes below (excluding EntityPersistenceTest)
    //                      equals CUSTOM METHOD COUNT: 0  ✓
    // -----------------------------------------------------------------------

    @Nested
    @DisplayName("EntityPersistenceTest")
    class EntityPersistenceTest {
        @Test
        @DisplayName("shouldPersistAndRetrieveEntity_whenAllFieldsAreValid")
        void shouldPersistAndRetrieveEntity_whenAllFieldsAreValid() {
            CusfEntity entity = buildEntity(10001);

            testEntityManager.persist(entity);
            testEntityManager.flush();
            testEntityManager.clear();

            CusfEntity found = repository.findById(10001).orElse(null);

            assertNotNull(found, "Entity should be retrievable by primary key");
            assertEquals(10001, found.getCustomerNumber());
            assertEquals("Test Company Ltd", found.getCompanyName());
            assertEquals("DC", found.getDistributorCode());
            assertEquals("A", found.getStatus());
            assertEquals("01234567890", found.getPhoneNumber());
            assertEquals("123", found.getPhoneExtension());
            assertEquals(LocalDate.of(2024, 3, 15), found.getLastContactDate());
            assertEquals(LocalDate.of(2024, 6, 15), found.getNextContactDate());
            assertEquals("John Doe", found.getContactName());
            assertEquals("Mr", found.getSalutation());
            assertEquals("Manager", found.getJobTitle());
            assertEquals("01234567891", found.getFaxNumber());
            assertEquals("john@example.com", found.getEmailAddress());
            assertEquals("www.example.com", found.getWebsite());
            assertEquals("123 Test Street", found.getAddressLine1());
            assertEquals("Test Area", found.getAddressLine2());
            assertEquals("Test City", found.getAddressLine3());
            assertEquals("Test Region", found.getAddressLine4());
            assertEquals("United Kingdom", found.getCountry());
            assertEquals("AB1 2CD", found.getPostCode());
            assertEquals("Comment one", found.getCommentLine1());
            assertEquals("Comment two", found.getCommentLine2());
            assertEquals("Comment three", found.getCommentLine3());
            assertEquals("DOC", found.getDocumentSent());
            assertEquals("L2", found.getLiteratureSent2());
            assertEquals("L3", found.getLiteratureSent3());
            assertEquals("L4", found.getLiteratureSent4());
            assertEquals("L5", found.getLiteratureSent5());
            assertEquals("L6", found.getLiteratureSent6());
            assertEquals("MC", found.getMachineName());
            assertEquals("PC", found.getProductCode());
            assertEquals("LC", found.getOriginalListCode());
            assertEquals("PRE", found.getDocumentPrefix());
            assertEquals(1, found.getLastLetterNumber());
            assertEquals("Special req", found.getSpecialRequirements());
            assertEquals("C", found.getCiscRiscIndicator());
            assertEquals("09876543210", found.getAlternatePhoneNumber1());
            assertEquals("09876543211", found.getAlternatePhoneNumber2());
            assertEquals("JDE", found.getSalespersonInitials());
            assertEquals("Y", found.getVerified());
            assertEquals("JDE", found.getVerifiedBy());
            assertEquals(LocalDate.of(2024, 1, 1), found.getVerificationDate());
            assertEquals("JDOE", found.getCreatedBy());
            assertEquals(LocalDate.of(2023, 6, 1), found.getCreatedDate());
            assertEquals("JDOE", found.getModifiedBy());
            assertEquals(LocalDate.of(2024, 3, 1), found.getModifiedDate());
            assertEquals(1, found.getOrganisation());
        }
    }
}
