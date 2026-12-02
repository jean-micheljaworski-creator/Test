package com.freschesolutions.custordmng.mapper.customergroup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.freschesolutions.custordmng.dto.customergroup.CustomerGroupDto;
import com.freschesolutions.custordmng.entity.CusgrpEntity;

@DisplayName("CustomerGroupDtoMapper")
class CustomerGroupDtoMapperTest {
    private CustomerGroupDtoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CustomerGroupDtoMapper();
    }

    // -------------------------------------------------------------------------
    // toDto
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("toDto(CusgrpEntity)")
    class ToDto {
        @Test
        @DisplayName("returns null when entity is null")
        void returnsNullWhenEntityIsNull() {
            CustomerGroupDto result = mapper.toDto(null);

            assertNull(result);
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("A1");
            entity.setDescription("Group A");

            CustomerGroupDto result = mapper.toDto(entity);

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps customerGroupCode correctly")
        void mapsCustomerGroupCodeCorrectly() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("B2");
            entity.setDescription("Group B");

            CustomerGroupDto result = mapper.toDto(entity);

            assertEquals("B2", result.getCustomerGroupCode());
        }

        @Test
        @DisplayName("maps description correctly")
        void mapsDescriptionCorrectly() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("C3");
            entity.setDescription("Premium Customer Group");

            CustomerGroupDto result = mapper.toDto(entity);

            assertEquals("Premium Customer Group", result.getDescription());
        }

        @Test
        @DisplayName("maps all fields correctly from a fully populated entity")
        void mapsAllFieldsFromFullyPopulatedEntity() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("Z9");
            entity.setDescription("Top-tier Enterprise Customers");

            CustomerGroupDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("Z9", result.getCustomerGroupCode());
            assertEquals("Top-tier Enterprise Customers", result.getDescription());
        }

        @Test
        @DisplayName("maps customerGroupCode with single-character value")
        void mapsCustomerGroupCodeWithSingleCharacter() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("X");
            entity.setDescription("Single Char Code Group");

            CustomerGroupDto result = mapper.toDto(entity);

            assertEquals("X", result.getCustomerGroupCode());
        }

        @Test
        @DisplayName("maps customerGroupCode at maximum length of 2 characters")
        void mapsCustomerGroupCodeAtMaxLength() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("ZZ");
            entity.setDescription("Max Code Group");

            CustomerGroupDto result = mapper.toDto(entity);

            assertEquals("ZZ", result.getCustomerGroupCode());
            assertEquals(2, result.getCustomerGroupCode().length());
        }

        @Test
        @DisplayName("maps description at maximum length of 40 characters")
        void mapsDescriptionAtMaxLength() {
            String maxLengthDescription = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789ABCD"; // 40 chars
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("M1");
            entity.setDescription(maxLengthDescription);

            CustomerGroupDto result = mapper.toDto(entity);

            assertEquals(maxLengthDescription, result.getDescription());
            assertEquals(40, result.getDescription().length());
        }

        @Test
        @DisplayName("maps entity with default empty description (entity default value)")
        void mapsEntityWithDefaultEmptyDescription() {
            // CusgrpEntity initializes description to "" by default
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("D1");
            // description is "" by default — not setting it

            CustomerGroupDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("D1", result.getCustomerGroupCode());
            assertEquals("", result.getDescription());
        }

        @Test
        @DisplayName("maps customerGroupCode independently of description — no cross-field contamination")
        void mapsCustomerGroupCodeIndependentlyOfDescription() {
            CusgrpEntity entity1 = new CusgrpEntity();
            entity1.setCustomerGroupCode("P1");
            entity1.setDescription("Group One");

            CusgrpEntity entity2 = new CusgrpEntity();
            entity2.setCustomerGroupCode("P2");
            entity2.setDescription("Group Two");

            CustomerGroupDto result1 = mapper.toDto(entity1);
            CustomerGroupDto result2 = mapper.toDto(entity2);

            assertEquals("P1", result1.getCustomerGroupCode());
            assertEquals("Group One", result1.getDescription());
            assertEquals("P2", result2.getCustomerGroupCode());
            assertEquals("Group Two", result2.getDescription());
        }

        @Test
        @DisplayName("maps null customerGroupCode field without throwing")
        void mapsNullCustomerGroupCodeFieldWithoutThrowing() {
            // customerGroupCode is @Id and not-null in DB, but the Java field can hold null;
            // the mapper does not guard individual fields — it just calls the setter.
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode(null);
            entity.setDescription("Some Description");

            CustomerGroupDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertNull(result.getCustomerGroupCode());
            assertEquals("Some Description", result.getDescription());
        }

        @Test
        @DisplayName("maps null description field without throwing")
        void mapsNullDescriptionFieldWithoutThrowing() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("N1");
            entity.setDescription(null);

            CustomerGroupDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("N1", result.getCustomerGroupCode());
            assertNull(result.getDescription());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("I1");
            entity.setDescription("Independent Test");

            CustomerGroupDto result1 = mapper.toDto(entity);
            CustomerGroupDto result2 = mapper.toDto(entity);

            assertNotNull(result1);
            assertNotNull(result2);
            // Must be different object references
            assert result1 != result2;
            assertEquals(result1.getCustomerGroupCode(), result2.getCustomerGroupCode());
            assertEquals(result1.getDescription(), result2.getDescription());
        }
    }
}
