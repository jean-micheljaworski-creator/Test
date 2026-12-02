package com.freschesolutions.custordmng.mapper.distributor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.freschesolutions.custordmng.dto.distributor.DistributorDto;
import com.freschesolutions.custordmng.entity.DistsEntity;

@DisplayName("DistributorMapper")
class DistributorMapperTest {
    private DistributorMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new DistributorMapper();
    }

    // -------------------------------------------------------------------------
    // toDto
    // -------------------------------------------------------------------------

    @Nested
    @DisplayName("toDto(DistsEntity)")
    class ToDto {
        @Test
        @DisplayName("returns null when entity is null")
        void returnsNullWhenEntityIsNull() {
            DistributorDto result = mapper.toDto(null);

            assertNull(result);
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("A1");
            entity.setDescription("Distributor A");

            DistributorDto result = mapper.toDto(entity);

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps distributionCode correctly")
        void mapsDistributionCodeCorrectly() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("B2");
            entity.setDescription("Distributor B");

            DistributorDto result = mapper.toDto(entity);

            assertEquals("B2", result.getDistributionCode());
        }

        @Test
        @DisplayName("maps description correctly")
        void mapsDescriptionCorrectly() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("C3");
            entity.setDescription("Primary Distribution Channel");

            DistributorDto result = mapper.toDto(entity);

            assertEquals("Primary Distribution Channel", result.getDescription());
        }

        @Test
        @DisplayName("maps all fields correctly from a fully populated entity")
        void mapsAllFieldsFromFullyPopulatedEntity() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("Z9");
            entity.setDescription("Top-tier Distribution Network");

            DistributorDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("Z9", result.getDistributionCode());
            assertEquals("Top-tier Distribution Network", result.getDescription());
        }

        @Test
        @DisplayName("maps distributionCode with single-character value")
        void mapsDistributionCodeWithSingleCharacter() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("X");
            entity.setDescription("Single Char Code Distributor");

            DistributorDto result = mapper.toDto(entity);

            assertEquals("X", result.getDistributionCode());
        }

        @Test
        @DisplayName("maps distributionCode at maximum length of 2 characters")
        void mapsDistributionCodeAtMaxLength() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("ZZ");
            entity.setDescription("Max Code Distributor");

            DistributorDto result = mapper.toDto(entity);

            assertEquals("ZZ", result.getDistributionCode());
            assertEquals(2, result.getDistributionCode().length());
        }

        @Test
        @DisplayName("maps description at maximum length of 34 characters")
        void mapsDescriptionAtMaxLength() {
            String maxLengthDescription = "ABCDEFGHIJKLMNOPQRSTUVWXYZ01234567"; // 34 chars
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("M1");
            entity.setDescription(maxLengthDescription);

            DistributorDto result = mapper.toDto(entity);

            assertEquals(maxLengthDescription, result.getDescription());
            assertEquals(34, result.getDescription().length());
        }

        @Test
        @DisplayName("maps entity with default empty description (entity default value)")
        void mapsEntityWithDefaultEmptyDescription() {
            // DistsEntity initializes description to "" by default
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("D1");
            // description is "" by default — not setting it

            DistributorDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("D1", result.getDistributionCode());
            assertEquals("", result.getDescription());
        }

        @Test
        @DisplayName("maps distributionCode independently of description — no cross-field contamination")
        void mapsDistributionCodeIndependentlyOfDescription() {
            DistsEntity entity1 = new DistsEntity();
            entity1.setDistributionCode("P1");
            entity1.setDescription("Distributor One");

            DistsEntity entity2 = new DistsEntity();
            entity2.setDistributionCode("P2");
            entity2.setDescription("Distributor Two");

            DistributorDto result1 = mapper.toDto(entity1);
            DistributorDto result2 = mapper.toDto(entity2);

            assertEquals("P1", result1.getDistributionCode());
            assertEquals("Distributor One", result1.getDescription());
            assertEquals("P2", result2.getDistributionCode());
            assertEquals("Distributor Two", result2.getDescription());
        }

        @Test
        @DisplayName("maps null distributionCode field without throwing")
        void mapsNullDistributionCodeFieldWithoutThrowing() {
            // distributionCode is @Id and not-null in DB, but the Java field can hold null;
            // the mapper does not guard individual fields — it just calls the setter.
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode(null);
            entity.setDescription("Some Description");

            DistributorDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertNull(result.getDistributionCode());
            assertEquals("Some Description", result.getDescription());
        }

        @Test
        @DisplayName("maps null description field without throwing")
        void mapsNullDescriptionFieldWithoutThrowing() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("N1");
            entity.setDescription(null);

            DistributorDto result = mapper.toDto(entity);

            assertNotNull(result);
            assertEquals("N1", result.getDistributionCode());
            assertNull(result.getDescription());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("I1");
            entity.setDescription("Independent Test");

            DistributorDto result1 = mapper.toDto(entity);
            DistributorDto result2 = mapper.toDto(entity);

            assertNotNull(result1);
            assertNotNull(result2);
            // Must be different object references
            assert result1 != result2;
            assertEquals(result1.getDistributionCode(), result2.getDistributionCode());
            assertEquals(result1.getDescription(), result2.getDescription());
        }
    }
}
