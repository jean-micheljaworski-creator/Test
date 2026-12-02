package com.freschesolutions.custordmng.mapper.customerdetail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailCustomerGroupDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailCustomerGroupPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDistributorDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDistributorPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailProspectCustomerDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailProspectCustomerPagedListDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailSalespersonDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailSalespersonPagedListDto;
import com.freschesolutions.custordmng.entity.Cusfl3Entity;
import com.freschesolutions.custordmng.entity.CusgrpEntity;
import com.freschesolutions.custordmng.entity.DistsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerDetailReferenceMapper")
class CustomerDetailReferenceMapperTest {
    private CustomerDetailReferenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CustomerDetailReferenceMapper();
    }

    // ── Customer Group ──────────────────────────────────────────────────────

    @Nested
    @DisplayName("toCustomerGroupDto")
    class ToCustomerGroupDto {
        @Test
        @DisplayName("maps all fields correctly")
        void mapsAllFieldsCorrectly() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("AB");
            entity.setDescription("Alpha Beta Group");

            CustomerDetailCustomerGroupDto dto = mapper.toCustomerGroupDto(entity);

            assertNotNull(dto);
            assertEquals("AB", dto.getCustomerGroupCode());
            assertEquals("Alpha Beta Group", dto.getDescription());
        }

        @Test
        @DisplayName("maps empty string fields")
        void mapsEmptyStringFields() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("X");
            entity.setDescription("");

            CustomerDetailCustomerGroupDto dto = mapper.toCustomerGroupDto(entity);

            assertEquals("X", dto.getCustomerGroupCode());
            assertEquals("", dto.getDescription());
        }

        @Test
        @DisplayName("maps null field values without throwing")
        void mapsNullFieldValues() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode(null);
            entity.setDescription(null);

            CustomerDetailCustomerGroupDto dto = mapper.toCustomerGroupDto(entity);

            assertNotNull(dto);
            assertEquals(null, dto.getCustomerGroupCode());
            assertEquals(null, dto.getDescription());
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNpeWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toCustomerGroupDto(null));
        }
    }

    @Nested
    @DisplayName("toCustomerGroupPagedListDto")
    class ToCustomerGroupPagedListDto {
        @Mock
        private Page<CusgrpEntity> page;

        @Test
        @DisplayName("maps paged list with multiple items correctly")
        void mapsPagedListWithMultipleItems() {
            CusgrpEntity entity1 = new CusgrpEntity();
            entity1.setCustomerGroupCode("AA");
            entity1.setDescription("Alpha");

            CusgrpEntity entity2 = new CusgrpEntity();
            entity2.setCustomerGroupCode("BB");
            entity2.setDescription("Beta");

            when(page.getContent()).thenReturn(List.of(entity1, entity2));
            when(page.getTotalElements()).thenReturn(2L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(20);

            CustomerDetailCustomerGroupPagedListDto dto = mapper.toCustomerGroupPagedListDto(page);

            assertNotNull(dto);
            assertEquals(2, dto.getItems().size());
            assertEquals("AA", dto.getItems().get(0).getCustomerGroupCode());
            assertEquals("Alpha", dto.getItems().get(0).getDescription());
            assertEquals("BB", dto.getItems().get(1).getCustomerGroupCode());
            assertEquals("Beta", dto.getItems().get(1).getDescription());
            assertEquals(2L, dto.getTotalElements());
            assertEquals(1, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(20, dto.getSize());
        }

        @Test
        @DisplayName("maps paged list with single item correctly")
        void mapsPagedListWithSingleItem() {
            CusgrpEntity entity = new CusgrpEntity();
            entity.setCustomerGroupCode("GR");
            entity.setDescription("Group Description");

            when(page.getContent()).thenReturn(List.of(entity));
            when(page.getTotalElements()).thenReturn(1L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailCustomerGroupPagedListDto dto = mapper.toCustomerGroupPagedListDto(page);

            assertNotNull(dto);
            assertEquals(1, dto.getItems().size());
            assertEquals("GR", dto.getItems().get(0).getCustomerGroupCode());
        }

        @Test
        @DisplayName("maps paged list with empty content correctly")
        void mapsPagedListWithEmptyContent() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(0L);
            when(page.getTotalPages()).thenReturn(0);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailCustomerGroupPagedListDto dto = mapper.toCustomerGroupPagedListDto(page);

            assertNotNull(dto);
            assertEquals(0, dto.getItems().size());
            assertEquals(0L, dto.getTotalElements());
            assertEquals(0, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("maps pagination fields correctly for non-first page")
        void mapsPaginationFieldsForNonFirstPage() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(55L);
            when(page.getTotalPages()).thenReturn(6);
            when(page.getNumber()).thenReturn(3);
            when(page.getSize()).thenReturn(10);

            CustomerDetailCustomerGroupPagedListDto dto = mapper.toCustomerGroupPagedListDto(page);

            assertEquals(55L, dto.getTotalElements());
            assertEquals(6, dto.getTotalPages());
            assertEquals(3, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("throws NullPointerException when page is null")
        void throwsNpeWhenPageIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toCustomerGroupPagedListDto(null));
        }
    }

    // ── Salesperson ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("toSalespersonDto")
    class ToSalespersonDto {
        @Test
        @DisplayName("maps all fields correctly")
        void mapsAllFieldsCorrectly() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("JDO");
            entity.setFullName("John Doe");

            CustomerDetailSalespersonDto dto = mapper.toSalespersonDto(entity);

            assertNotNull(dto);
            assertEquals("JDO", dto.getPersonId());
            assertEquals("John Doe", dto.getFullName());
        }

        @Test
        @DisplayName("maps empty string fields")
        void mapsEmptyStringFields() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("A");
            entity.setFullName("");

            CustomerDetailSalespersonDto dto = mapper.toSalespersonDto(entity);

            assertEquals("A", dto.getPersonId());
            assertEquals("", dto.getFullName());
        }

        @Test
        @DisplayName("maps null field values without throwing")
        void mapsNullFieldValues() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId(null);
            entity.setFullName(null);

            CustomerDetailSalespersonDto dto = mapper.toSalespersonDto(entity);

            assertNotNull(dto);
            assertEquals(null, dto.getPersonId());
            assertEquals(null, dto.getFullName());
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNpeWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toSalespersonDto(null));
        }
    }

    @Nested
    @DisplayName("toSalespersonPagedListDto")
    class ToSalespersonPagedListDto {
        @Mock
        private Page<SlmenEntity> page;

        @Test
        @DisplayName("maps paged list with multiple items correctly")
        void mapsPagedListWithMultipleItems() {
            SlmenEntity entity1 = new SlmenEntity();
            entity1.setPersonId("ABC");
            entity1.setFullName("Alice Brown Clark");

            SlmenEntity entity2 = new SlmenEntity();
            entity2.setPersonId("XYZ");
            entity2.setFullName("Xavier Yates Zimmerman");

            when(page.getContent()).thenReturn(List.of(entity1, entity2));
            when(page.getTotalElements()).thenReturn(2L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(20);

            CustomerDetailSalespersonPagedListDto dto = mapper.toSalespersonPagedListDto(page);

            assertNotNull(dto);
            assertEquals(2, dto.getItems().size());
            assertEquals("ABC", dto.getItems().get(0).getPersonId());
            assertEquals("Alice Brown Clark", dto.getItems().get(0).getFullName());
            assertEquals("XYZ", dto.getItems().get(1).getPersonId());
            assertEquals("Xavier Yates Zimmerman", dto.getItems().get(1).getFullName());
            assertEquals(2L, dto.getTotalElements());
            assertEquals(1, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(20, dto.getSize());
        }

        @Test
        @DisplayName("maps paged list with single item correctly")
        void mapsPagedListWithSingleItem() {
            SlmenEntity entity = new SlmenEntity();
            entity.setPersonId("SLM");
            entity.setFullName("Sales Manager");

            when(page.getContent()).thenReturn(List.of(entity));
            when(page.getTotalElements()).thenReturn(1L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailSalespersonPagedListDto dto = mapper.toSalespersonPagedListDto(page);

            assertNotNull(dto);
            assertEquals(1, dto.getItems().size());
            assertEquals("SLM", dto.getItems().get(0).getPersonId());
        }

        @Test
        @DisplayName("maps paged list with empty content correctly")
        void mapsPagedListWithEmptyContent() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(0L);
            when(page.getTotalPages()).thenReturn(0);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailSalespersonPagedListDto dto = mapper.toSalespersonPagedListDto(page);

            assertNotNull(dto);
            assertEquals(0, dto.getItems().size());
            assertEquals(0L, dto.getTotalElements());
            assertEquals(0, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("maps pagination fields correctly for non-first page")
        void mapsPaginationFieldsForNonFirstPage() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(100L);
            when(page.getTotalPages()).thenReturn(10);
            when(page.getNumber()).thenReturn(5);
            when(page.getSize()).thenReturn(10);

            CustomerDetailSalespersonPagedListDto dto = mapper.toSalespersonPagedListDto(page);

            assertEquals(100L, dto.getTotalElements());
            assertEquals(10, dto.getTotalPages());
            assertEquals(5, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("throws NullPointerException when page is null")
        void throwsNpeWhenPageIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toSalespersonPagedListDto(null));
        }
    }

    // ── Distributor ─────────────────────────────────────────────────────────

    @Nested
    @DisplayName("toDistributorDto")
    class ToDistributorDto {
        @Test
        @DisplayName("maps all fields correctly")
        void mapsAllFieldsCorrectly() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("DX");
            entity.setDescription("Direct Express Distributor");

            CustomerDetailDistributorDto dto = mapper.toDistributorDto(entity);

            assertNotNull(dto);
            assertEquals("DX", dto.getDistributionCode());
            assertEquals("Direct Express Distributor", dto.getDescription());
        }

        @Test
        @DisplayName("maps empty string fields")
        void mapsEmptyStringFields() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("A");
            entity.setDescription("");

            CustomerDetailDistributorDto dto = mapper.toDistributorDto(entity);

            assertEquals("A", dto.getDistributionCode());
            assertEquals("", dto.getDescription());
        }

        @Test
        @DisplayName("maps null field values without throwing")
        void mapsNullFieldValues() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode(null);
            entity.setDescription(null);

            CustomerDetailDistributorDto dto = mapper.toDistributorDto(entity);

            assertNotNull(dto);
            assertEquals(null, dto.getDistributionCode());
            assertEquals(null, dto.getDescription());
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNpeWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toDistributorDto(null));
        }
    }

    @Nested
    @DisplayName("toDistributorPagedListDto")
    class ToDistributorPagedListDto {
        @Mock
        private Page<DistsEntity> page;

        @Test
        @DisplayName("maps paged list with multiple items correctly")
        void mapsPagedListWithMultipleItems() {
            DistsEntity entity1 = new DistsEntity();
            entity1.setDistributionCode("D1");
            entity1.setDescription("First Distributor");

            DistsEntity entity2 = new DistsEntity();
            entity2.setDistributionCode("D2");
            entity2.setDescription("Second Distributor");

            when(page.getContent()).thenReturn(List.of(entity1, entity2));
            when(page.getTotalElements()).thenReturn(2L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(20);

            CustomerDetailDistributorPagedListDto dto = mapper.toDistributorPagedListDto(page);

            assertNotNull(dto);
            assertEquals(2, dto.getItems().size());
            assertEquals("D1", dto.getItems().get(0).getDistributionCode());
            assertEquals("First Distributor", dto.getItems().get(0).getDescription());
            assertEquals("D2", dto.getItems().get(1).getDistributionCode());
            assertEquals("Second Distributor", dto.getItems().get(1).getDescription());
            assertEquals(2L, dto.getTotalElements());
            assertEquals(1, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(20, dto.getSize());
        }

        @Test
        @DisplayName("maps paged list with single item correctly")
        void mapsPagedListWithSingleItem() {
            DistsEntity entity = new DistsEntity();
            entity.setDistributionCode("ZX");
            entity.setDescription("Zone X Distribution");

            when(page.getContent()).thenReturn(List.of(entity));
            when(page.getTotalElements()).thenReturn(1L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailDistributorPagedListDto dto = mapper.toDistributorPagedListDto(page);

            assertNotNull(dto);
            assertEquals(1, dto.getItems().size());
            assertEquals("ZX", dto.getItems().get(0).getDistributionCode());
        }

        @Test
        @DisplayName("maps paged list with empty content correctly")
        void mapsPagedListWithEmptyContent() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(0L);
            when(page.getTotalPages()).thenReturn(0);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailDistributorPagedListDto dto = mapper.toDistributorPagedListDto(page);

            assertNotNull(dto);
            assertEquals(0, dto.getItems().size());
            assertEquals(0L, dto.getTotalElements());
            assertEquals(0, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("maps pagination fields correctly for non-first page")
        void mapsPaginationFieldsForNonFirstPage() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(42L);
            when(page.getTotalPages()).thenReturn(5);
            when(page.getNumber()).thenReturn(2);
            when(page.getSize()).thenReturn(10);

            CustomerDetailDistributorPagedListDto dto = mapper.toDistributorPagedListDto(page);

            assertEquals(42L, dto.getTotalElements());
            assertEquals(5, dto.getTotalPages());
            assertEquals(2, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("throws NullPointerException when page is null")
        void throwsNpeWhenPageIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toDistributorPagedListDto(null));
        }
    }

    // ── Prospect/Customer ───────────────────────────────────────────────────

    @Nested
    @DisplayName("toProspectCustomerDto")
    class ToProspectCustomerDto {
        @Test
        @DisplayName("maps all fields correctly")
        void mapsAllFieldsCorrectly() {
            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(12345);
            entity.setCompanyName("Acme Corporation");

            CustomerDetailProspectCustomerDto dto = mapper.toProspectCustomerDto(entity);

            assertNotNull(dto);
            assertEquals(12345, dto.getCustomerNumber());
            assertEquals("Acme Corporation", dto.getCompanyName());
        }

        @Test
        @DisplayName("maps minimum customer number correctly")
        void mapsMinimumCustomerNumber() {
            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(1);
            entity.setCompanyName("Small Co");

            CustomerDetailProspectCustomerDto dto = mapper.toProspectCustomerDto(entity);

            assertEquals(1, dto.getCustomerNumber());
            assertEquals("Small Co", dto.getCompanyName());
        }

        @Test
        @DisplayName("maps maximum customer number correctly")
        void mapsMaximumCustomerNumber() {
            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(99999);
            entity.setCompanyName("Big Corporation");

            CustomerDetailProspectCustomerDto dto = mapper.toProspectCustomerDto(entity);

            assertEquals(99999, dto.getCustomerNumber());
            assertEquals("Big Corporation", dto.getCompanyName());
        }

        @Test
        @DisplayName("maps empty company name without throwing")
        void mapsEmptyCompanyName() {
            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(500);
            entity.setCompanyName("");

            CustomerDetailProspectCustomerDto dto = mapper.toProspectCustomerDto(entity);

            assertNotNull(dto);
            assertEquals(500, dto.getCustomerNumber());
            assertEquals("", dto.getCompanyName());
        }

        @Test
        @DisplayName("maps null field values without throwing")
        void mapsNullFieldValues() {
            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(null);
            entity.setCompanyName(null);

            CustomerDetailProspectCustomerDto dto = mapper.toProspectCustomerDto(entity);

            assertNotNull(dto);
            assertEquals(null, dto.getCustomerNumber());
            assertEquals(null, dto.getCompanyName());
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNpeWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toProspectCustomerDto(null));
        }
    }

    @Nested
    @DisplayName("toProspectCustomerPagedListDto")
    class ToProspectCustomerPagedListDto {
        @Mock
        private Page<Cusfl3Entity> page;

        @Test
        @DisplayName("maps paged list with multiple items correctly")
        void mapsPagedListWithMultipleItems() {
            Cusfl3Entity entity1 = new Cusfl3Entity();
            entity1.setCustomerNumber(100);
            entity1.setCompanyName("First Company");

            Cusfl3Entity entity2 = new Cusfl3Entity();
            entity2.setCustomerNumber(200);
            entity2.setCompanyName("Second Company");

            when(page.getContent()).thenReturn(List.of(entity1, entity2));
            when(page.getTotalElements()).thenReturn(2L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(20);

            CustomerDetailProspectCustomerPagedListDto dto = mapper.toProspectCustomerPagedListDto(page);

            assertNotNull(dto);
            assertEquals(2, dto.getItems().size());
            assertEquals(100, dto.getItems().get(0).getCustomerNumber());
            assertEquals("First Company", dto.getItems().get(0).getCompanyName());
            assertEquals(200, dto.getItems().get(1).getCustomerNumber());
            assertEquals("Second Company", dto.getItems().get(1).getCompanyName());
            assertEquals(2L, dto.getTotalElements());
            assertEquals(1, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(20, dto.getSize());
        }

        @Test
        @DisplayName("maps paged list with single item correctly")
        void mapsPagedListWithSingleItem() {
            Cusfl3Entity entity = new Cusfl3Entity();
            entity.setCustomerNumber(777);
            entity.setCompanyName("Lucky Seven Ltd");

            when(page.getContent()).thenReturn(List.of(entity));
            when(page.getTotalElements()).thenReturn(1L);
            when(page.getTotalPages()).thenReturn(1);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailProspectCustomerPagedListDto dto = mapper.toProspectCustomerPagedListDto(page);

            assertNotNull(dto);
            assertEquals(1, dto.getItems().size());
            assertEquals(777, dto.getItems().get(0).getCustomerNumber());
        }

        @Test
        @DisplayName("maps paged list with empty content correctly")
        void mapsPagedListWithEmptyContent() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(0L);
            when(page.getTotalPages()).thenReturn(0);
            when(page.getNumber()).thenReturn(0);
            when(page.getSize()).thenReturn(10);

            CustomerDetailProspectCustomerPagedListDto dto = mapper.toProspectCustomerPagedListDto(page);

            assertNotNull(dto);
            assertEquals(0, dto.getItems().size());
            assertEquals(0L, dto.getTotalElements());
            assertEquals(0, dto.getTotalPages());
            assertEquals(0, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("maps pagination fields correctly for non-first page")
        void mapsPaginationFieldsForNonFirstPage() {
            when(page.getContent()).thenReturn(Collections.emptyList());
            when(page.getTotalElements()).thenReturn(250L);
            when(page.getTotalPages()).thenReturn(25);
            when(page.getNumber()).thenReturn(7);
            when(page.getSize()).thenReturn(10);

            CustomerDetailProspectCustomerPagedListDto dto = mapper.toProspectCustomerPagedListDto(page);

            assertEquals(250L, dto.getTotalElements());
            assertEquals(25, dto.getTotalPages());
            assertEquals(7, dto.getPage());
            assertEquals(10, dto.getSize());
        }

        @Test
        @DisplayName("throws NullPointerException when page is null")
        void throwsNpeWhenPageIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toProspectCustomerPagedListDto(null));
        }
    }
}
