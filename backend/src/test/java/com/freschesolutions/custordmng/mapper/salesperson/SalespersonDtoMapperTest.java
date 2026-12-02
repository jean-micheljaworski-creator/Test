package com.freschesolutions.custordmng.mapper.salesperson;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.freschesolutions.custordmng.dto.salesperson.SalespersonDto;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@DisplayName("SalespersonDtoMapper")
class SalespersonDtoMapperTest {
    private SalespersonDtoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new SalespersonDtoMapper();
    }

    // -------------------------------------------------------------------------
    // toDto
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("toDto(SlmenEntity)")
    class ToDto {
        @Test
        @DisplayName("returns null when entity is null")
        void returnsNullWhenEntityIsNull() {
            SalespersonDto result = mapper.toDto(null);

            assertNull(result);
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("A01");
            entity.setFullName("John Doe");

            SalespersonDto result = mapper.toDto(entity);

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps personId correctly")
        void mapsPersonIdCorrectly() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("A01");
            entity.setFullName("John Doe");

            SalespersonDto result = mapper.toDto(entity);

            assertEquals("A01", result.getPersonId());
        }

        @Test
        @DisplayName("maps fullName correctly")
        void mapsFullNameCorrectly() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("B02");
            entity.setFullName("Jane Smith");

            SalespersonDto result = mapper.toDto(entity);

            assertEquals("Jane Smith", result.getFullName());
        }

        @Test
        @DisplayName("maps all fields correctly from a fully populated entity")
        void mapsAllFieldsFromFullyPopulatedEntity() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("Z99");
            entity.setFullName("Alice Wonderland Sales Rep Jr.");

            SalespersonDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("Z99", result.getPersonId());
            assertEquals("Alice Wonderland Sales Rep Jr.", result.getFullName());
        }

        @Test
        @DisplayName("maps personId with single-character value")
        void mapsPersonIdWithSingleCharacter() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("X");
            entity.setFullName("Short Id Person");

            SalespersonDto result = mapper.toDto(entity);

            assertEquals("X", result.getPersonId());
        }

        @Test
        @DisplayName("maps personId at maximum length of 3 characters")
        void mapsPersonIdAtMaxLength() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("ZZZ");
            entity.setFullName("Max Code Person");

            SalespersonDto result = mapper.toDto(entity);

            assertEquals("ZZZ", result.getPersonId());
        }

        @Test
        @DisplayName("maps fullName at maximum length of 34 characters")
        void mapsFullNameAtMaxLength() {
            String maxLengthName = "ABCDEFGHIJKLMNOPQRSTUVWXYZ12345678"; // 34 chars
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("M01");
            entity.setFullName(maxLengthName);

            SalespersonDto result = mapper.toDto(entity);

            assertEquals(maxLengthName, result.getFullName());
            assertEquals(34, result.getFullName().length());
        }

        @Test
        @DisplayName("maps entity with default empty fullName (entity default value)")
        void mapsEntityWithDefaultEmptyFullName() {
            // SlmenEntity initializes fullName to "" by default
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("D01");
            // fullName is "" by default — not setting it

            SalespersonDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("D01", result.getPersonId());
            assertEquals("", result.getFullName());
        }

        @Test
        @DisplayName("maps personId independently of fullName — no cross-field contamination")
        void mapsPersonIdIndependentlyOfFullName() {
            SlmenEntity entity1 = new SlmenEntity();
            entity1.setPersonId("P01");
            entity1.setFullName("Person One");

            SlmenEntity entity2 = new SlmenEntity();
            entity2.setPersonId("P02");
            entity2.setFullName("Person Two");

            SalespersonDto result1 = mapper.toDto(entity1);
            SalespersonDto result2 = mapper.toDto(entity2);

            assertEquals("P01", result1.getPersonId());
            assertEquals("Person One", result1.getFullName());
            assertEquals("P02", result2.getPersonId());
            assertEquals("Person Two", result2.getFullName());
        }

        @Test
        @DisplayName("maps null personId field without throwing")
        void mapsNullPersonIdFieldWithoutThrowing() {
            // personId is @Id and not-null in DB, but the Java field itself can hold null;
            // the mapper does not guard individual fields — it just calls the setter.
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId(null);
            entity.setFullName("Some Name");

            SalespersonDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertNull(result.getPersonId());
            assertEquals("Some Name", result.getFullName());
        }

        @Test
        @DisplayName("maps null fullName field without throwing")
        void mapsNullFullNameFieldWithoutThrowing() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("N01");
            entity.setFullName(null);

            SalespersonDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("N01", result.getPersonId());
            assertNull(result.getFullName());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("I01");
            entity.setFullName("Independent Test");

            SalespersonDto result1 = mapper.toDto(entity);
            SalespersonDto result2 = mapper.toDto(entity);

            assertNotNull(result1);
            assertNotNull(result2);
            // Must be different object references
            assert result1 != result2;
            assertEquals(result1.getPersonId(), result2.getPersonId());
            assertEquals(result1.getFullName(), result2.getFullName());
        }
    }
}
