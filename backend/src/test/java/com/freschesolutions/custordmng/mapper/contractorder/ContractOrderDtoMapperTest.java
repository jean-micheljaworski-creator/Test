package com.freschesolutions.custordmng.mapper.contractorder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import com.freschesolutions.custordmng.dto.contractorder.ContractOrderCreateRequestDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderListItemDto;
import com.freschesolutions.custordmng.dto.contractorder.ContractOrderUpdateRequestDto;
import com.freschesolutions.custordmng.entity.ConhdrEntity;
import com.freschesolutions.custordmng.entity.Conhdrl1Entity;
import com.freschesolutions.custordmng.entity.CustsEntity;
import com.freschesolutions.custordmng.entity.OrdstsEntity;
import com.freschesolutions.custordmng.entity.SlmenEntity;

@DisplayName("ContractOrderDtoMapper")
class ContractOrderDtoMapperTest {
    private static final String STATUS_DESCRIPTION_FALLBACK = "--------------------";
    private static final String REP_NAME_FALLBACK = "----------------------------------";

    private ContractOrderDtoMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ContractOrderDtoMapper();
    }

    // -------------------------------------------------------------------------
    // Helper factories
    // -------------------------------------------------------------------------

    private ConhdrEntity buildConhdrEntity() {
        ConhdrEntity e = new ConhdrEntity();
        e.setContractNumber(100001);
        e.setDebtorCode("DEBTOR001");
        e.setCustomerReference("CUSTREF001");
        e.setContractDate(LocalDate.of(2024, 3, 15));
        e.setStatus("01");
        e.setRepCode("R01");
        e.setContractValue(new BigDecimal("12500.50"));
        e.setAddressLine1("123 Main Street");
        e.setAddressLine2("Suite 400");
        e.setAddressLine3("Business Park");
        e.setAddressLine4("Industrial Zone");
        e.setPostCode("AB12 3CD");
        e.setCountry("GBR");
        return e;
    }

    private Conhdrl1Entity buildConhdrl1Entity() {
        Conhdrl1Entity e = new Conhdrl1Entity();
        e.setContractNumber(200002);
        e.setDebtorCode("DEBTOR002");
        e.setCustomerReference("LISTREF001");
        e.setContractDate(LocalDate.of(2024, 6, 20));
        e.setStatus("02");
        e.setContractValue(new BigDecimal("9999.99"));
        return e;
    }

    private OrdstsEntity buildOrdsts() {
        OrdstsEntity o = new OrdstsEntity();
        o.setStatusCode("01");
        o.setDescription("Active");
        return o;
    }

    private SlmenEntity buildSlmen() {
        SlmenEntity s = new SlmenEntity();
        s.setPersonId("R01");
        s.setFullName("Jane Representative");
        return s;
    }

    private CustsEntity buildCusts() {
        CustsEntity c = new CustsEntity();
        c.setCustomerCode("CUST001");
        c.setName("Test Customer Ltd");
        return c;
    }

    private ContractOrderCreateRequestDto buildCreateRequest() {
        ContractOrderCreateRequestDto req = new ContractOrderCreateRequestDto();
        req.setContractNumber(300003);
        req.setDebtorCode("DEBTOR003");
        req.setCustomerReference("CREATEREF");
        req.setContractDate(LocalDate.of(2024, 9, 1));
        req.setStatus("03");
        req.setRepCode("R03");
        req.setContractValue(55000.75);
        req.setAddressLine1("456 Oak Avenue");
        req.setAddressLine2("Floor 2");
        req.setAddressLine3("Tech Quarter");
        req.setAddressLine4("Northside");
        req.setPostCode("XY99 8ZZ");
        req.setCountry("IRL");
        return req;
    }

    private ContractOrderUpdateRequestDto buildUpdateRequest() {
        ContractOrderUpdateRequestDto req = new ContractOrderUpdateRequestDto();
        req.setDebtorCode("DEBTOR004");
        req.setCustomerReference("UPDATEREF");
        req.setContractDate(LocalDate.of(2024, 11, 30));
        req.setStatus("04");
        req.setRepCode("R04");
        req.setContractValue(72000.00);
        req.setAddressLine1("789 Pine Road");
        req.setAddressLine2("Block C");
        req.setAddressLine3("Enterprise Estate");
        req.setAddressLine4("Southgate");
        req.setPostCode("PQ10 5WW");
        req.setCountry("USA");
        return req;
    }

    // =========================================================================
    // toDto
    // =========================================================================

    @Nested
    @DisplayName("toDto(ConhdrEntity, OrdstsEntity, SlmenEntity, CustsEntity)")
    class ToDto {
        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNullPointerWhenEntityIsNull() {
            assertThrows(
                    NullPointerException.class, () -> mapper.toDto(null, buildOrdsts(), buildSlmen(), buildCusts()));
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), null, null, null);

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps contractNumber correctly")
        void mapsContractNumberCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractNumber(999999);

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals(999999, result.getContractNumber());
        }

        @Test
        @DisplayName("maps debtorCode correctly")
        void mapsDebtorCodeCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setDebtorCode("DEBTXYZ001");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("DEBTXYZ001", result.getDebtorCode());
        }

        @Test
        @DisplayName("maps customerName from custs when present")
        void mapsCustomerNameFromCustsWhenPresent() {
            CustsEntity custs = buildCusts();
            custs.setName("Acme Corporation");

            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), null, null, custs);

            assertEquals("Acme Corporation", result.getCustomerName());
        }

        @Test
        @DisplayName("maps customerName as null when custs is null")
        void mapsCustomerNameAsNullWhenCustsIsNull() {
            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), null, null, null);

            assertNull(result.getCustomerName());
        }

        @Test
        @DisplayName("maps customerReference correctly")
        void mapsCustomerReferenceCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setCustomerReference("MYREF12345678901");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("MYREF12345678901", result.getCustomerReference());
        }

        @Test
        @DisplayName("maps contractDate correctly when present")
        void mapsContractDateWhenPresent() {
            ConhdrEntity entity = buildConhdrEntity();
            LocalDate date = LocalDate.of(2023, 7, 4);
            entity.setContractDate(date);

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals(date, result.getContractDate());
        }

        @Test
        @DisplayName("maps contractDate as null when entity field is null")
        void mapsContractDateAsNullWhenFieldIsNull() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractDate(null);

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertNull(result.getContractDate());
        }

        @Test
        @DisplayName("maps status correctly")
        void mapsStatusCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setStatus("99");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("99", result.getStatus());
        }

        @Test
        @DisplayName("maps statusDescription from ordsts when present")
        void mapsStatusDescriptionFromOrdstsWhenPresent() {
            OrdstsEntity ordsts = buildOrdsts();
            ordsts.setDescription("Pending Review");

            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), ordsts, null, null);

            assertEquals("Pending Review", result.getStatusDescription());
        }

        @Test
        @DisplayName("maps statusDescription to fallback when ordsts is null")
        void mapsStatusDescriptionToFallbackWhenOrdstsIsNull() {
            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), null, null, null);

            assertEquals(STATUS_DESCRIPTION_FALLBACK, result.getStatusDescription());
        }

        @Test
        @DisplayName("maps repCode correctly")
        void mapsRepCodeCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setRepCode("R99");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("R99", result.getRepCode());
        }

        @Test
        @DisplayName("maps representativeName from slmen when present")
        void mapsRepresentativeNameFromSlmenWhenPresent() {
            SlmenEntity slmen = buildSlmen();
            slmen.setFullName("John Sales Manager");

            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), null, slmen, null);

            assertEquals("John Sales Manager", result.getRepresentativeName());
        }

        @Test
        @DisplayName("maps representativeName to fallback when slmen is null")
        void mapsRepresentativeNameToFallbackWhenSlmenIsNull() {
            ContractOrderDto result = mapper.toDto(buildConhdrEntity(), null, null, null);

            assertEquals(REP_NAME_FALLBACK, result.getRepresentativeName());
        }

        @Test
        @DisplayName("maps contractValue as doubleValue when field is non-null")
        void mapsContractValueWhenNonNull() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractValue(new BigDecimal("99999.99"));

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals(99999.99, result.getContractValue());
        }

        @Test
        @DisplayName("maps contractValue as 0.0 when entity field is null")
        void mapsContractValueAsZeroWhenFieldIsNull() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractValue(null);

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals(0.0, result.getContractValue());
        }

        @Test
        @DisplayName("maps contractValue of BigDecimal.ZERO as 0.0")
        void mapsContractValueOfBigDecimalZero() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractValue(BigDecimal.ZERO);

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals(0.0, result.getContractValue());
        }

        @Test
        @DisplayName("maps addressLine1 correctly")
        void mapsAddressLine1Correctly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setAddressLine1("1 Industrial Way");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("1 Industrial Way", result.getAddressLine1());
        }

        @Test
        @DisplayName("maps addressLine2 correctly")
        void mapsAddressLine2Correctly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setAddressLine2("Unit 7B");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("Unit 7B", result.getAddressLine2());
        }

        @Test
        @DisplayName("maps addressLine3 correctly")
        void mapsAddressLine3Correctly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setAddressLine3("Commerce Park");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("Commerce Park", result.getAddressLine3());
        }

        @Test
        @DisplayName("maps addressLine4 correctly")
        void mapsAddressLine4Correctly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setAddressLine4("County Dublin");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("County Dublin", result.getAddressLine4());
        }

        @Test
        @DisplayName("maps postCode correctly")
        void mapsPostCodeCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setPostCode("D02 XY45");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("D02 XY45", result.getPostCode());
        }

        @Test
        @DisplayName("maps country correctly")
        void mapsCountryCorrectly() {
            ConhdrEntity entity = buildConhdrEntity();
            entity.setCountry("ZAF");

            ContractOrderDto result = mapper.toDto(entity, null, null, null);

            assertEquals("ZAF", result.getCountry());
        }

        @Test
        @DisplayName("maps all fields correctly from fully populated inputs")
        void mapsAllFieldsFromFullyPopulatedInputs() {
            ConhdrEntity entity = buildConhdrEntity();
            OrdstsEntity ordsts = buildOrdsts();
            SlmenEntity slmen = buildSlmen();
            CustsEntity custs = buildCusts();

            ContractOrderDto result = mapper.toDto(entity, ordsts, slmen, custs);

            assertNotNull(result);
            assertEquals(100001, result.getContractNumber());
            assertEquals("DEBTOR001", result.getDebtorCode());
            assertEquals("Test Customer Ltd", result.getCustomerName());
            assertEquals("CUSTREF001", result.getCustomerReference());
            assertEquals(LocalDate.of(2024, 3, 15), result.getContractDate());
            assertEquals("01", result.getStatus());
            assertEquals("Active", result.getStatusDescription());
            assertEquals("R01", result.getRepCode());
            assertEquals("Jane Representative", result.getRepresentativeName());
            assertEquals(12500.50, result.getContractValue());
            assertEquals("123 Main Street", result.getAddressLine1());
            assertEquals("Suite 400", result.getAddressLine2());
            assertEquals("Business Park", result.getAddressLine3());
            assertEquals("Industrial Zone", result.getAddressLine4());
            assertEquals("AB12 3CD", result.getPostCode());
            assertEquals("GBR", result.getCountry());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            ConhdrEntity entity = buildConhdrEntity();

            ContractOrderDto result1 = mapper.toDto(entity, null, null, null);
            ContractOrderDto result2 = mapper.toDto(entity, null, null, null);

            assertNotNull(result1);
            assertNotNull(result2);
            assert result1 != result2;
            assertEquals(result1.getContractNumber(), result2.getContractNumber());
        }
    }

    // =========================================================================
    // toListItemDto
    // =========================================================================

    @Nested
    @DisplayName("toListItemDto(Conhdrl1Entity, OrdstsEntity, CustsEntity)")
    class ToListItemDto {
        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNullPointerWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toListItemDto(null, buildOrdsts(), buildCusts()));
        }

        @Test
        @DisplayName("returns non-null DTO when entity is valid")
        void returnsNonNullDtoForValidEntity() {
            ContractOrderListItemDto result = mapper.toListItemDto(buildConhdrl1Entity(), null, null);

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps contractNumber correctly")
        void mapsContractNumberCorrectly() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setContractNumber(888888);

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals(888888, result.getContractNumber());
        }

        @Test
        @DisplayName("maps debtorCode correctly")
        void mapsDebtorCodeCorrectly() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setDebtorCode("LISTDBT001");

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals("LISTDBT001", result.getDebtorCode());
        }

        @Test
        @DisplayName("maps customerName from custs when present")
        void mapsCustomerNameFromCustsWhenPresent() {
            CustsEntity custs = buildCusts();
            custs.setName("List Customer Inc");

            ContractOrderListItemDto result = mapper.toListItemDto(buildConhdrl1Entity(), null, custs);

            assertEquals("List Customer Inc", result.getCustomerName());
        }

        @Test
        @DisplayName("maps customerName as null when custs is null")
        void mapsCustomerNameAsNullWhenCustsIsNull() {
            ContractOrderListItemDto result = mapper.toListItemDto(buildConhdrl1Entity(), null, null);

            assertNull(result.getCustomerName());
        }

        @Test
        @DisplayName("maps customerReference correctly")
        void mapsCustomerReferenceCorrectly() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setCustomerReference("LISTCUSTREF99");

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals("LISTCUSTREF99", result.getCustomerReference());
        }

        @Test
        @DisplayName("maps contractDate correctly when present")
        void mapsContractDateWhenPresent() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            LocalDate date = LocalDate.of(2023, 12, 1);
            entity.setContractDate(date);

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals(date, result.getContractDate());
        }

        @Test
        @DisplayName("maps contractDate as null when entity field is null")
        void mapsContractDateAsNullWhenFieldIsNull() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setContractDate(null);

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertNull(result.getContractDate());
        }

        @Test
        @DisplayName("maps status correctly")
        void mapsStatusCorrectly() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setStatus("05");

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals("05", result.getStatus());
        }

        @Test
        @DisplayName("maps statusDescription from ordsts when present")
        void mapsStatusDescriptionFromOrdstsWhenPresent() {
            OrdstsEntity ordsts = buildOrdsts();
            ordsts.setDescription("Closed");

            ContractOrderListItemDto result = mapper.toListItemDto(buildConhdrl1Entity(), ordsts, null);

            assertEquals("Closed", result.getStatusDescription());
        }

        @Test
        @DisplayName("maps statusDescription to fallback when ordsts is null")
        void mapsStatusDescriptionToFallbackWhenOrdstsIsNull() {
            ContractOrderListItemDto result = mapper.toListItemDto(buildConhdrl1Entity(), null, null);

            assertEquals(STATUS_DESCRIPTION_FALLBACK, result.getStatusDescription());
        }

        @Test
        @DisplayName("maps contractValue as doubleValue when field is non-null")
        void mapsContractValueWhenNonNull() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setContractValue(new BigDecimal("75000.25"));

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals(75000.25, result.getContractValue());
        }

        @Test
        @DisplayName("maps contractValue as 0.0 when entity field is null")
        void mapsContractValueAsZeroWhenFieldIsNull() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setContractValue(null);

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals(0.0, result.getContractValue());
        }

        @Test
        @DisplayName("maps contractValue of BigDecimal.ZERO as 0.0")
        void mapsContractValueOfBigDecimalZero() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            entity.setContractValue(BigDecimal.ZERO);

            ContractOrderListItemDto result = mapper.toListItemDto(entity, null, null);

            assertEquals(0.0, result.getContractValue());
        }

        @Test
        @DisplayName("maps all fields correctly from fully populated inputs")
        void mapsAllFieldsFromFullyPopulatedInputs() {
            Conhdrl1Entity entity = buildConhdrl1Entity();
            OrdstsEntity ordsts = buildOrdsts();
            CustsEntity custs = buildCusts();

            ContractOrderListItemDto result = mapper.toListItemDto(entity, ordsts, custs);

            assertNotNull(result);
            assertEquals(200002, result.getContractNumber());
            assertEquals("DEBTOR002", result.getDebtorCode());
            assertEquals("Test Customer Ltd", result.getCustomerName());
            assertEquals("LISTREF001", result.getCustomerReference());
            assertEquals(LocalDate.of(2024, 6, 20), result.getContractDate());
            assertEquals("02", result.getStatus());
            assertEquals("Active", result.getStatusDescription());
            assertEquals(9999.99, result.getContractValue());
        }

        @Test
        @DisplayName("each call produces an independent DTO instance")
        void eachCallProducesIndependentDtoInstance() {
            Conhdrl1Entity entity = buildConhdrl1Entity();

            ContractOrderListItemDto result1 = mapper.toListItemDto(entity, null, null);
            ContractOrderListItemDto result2 = mapper.toListItemDto(entity, null, null);

            assertNotNull(result1);
            assertNotNull(result2);
            assert result1 != result2;
            assertEquals(result1.getContractNumber(), result2.getContractNumber());
        }
    }

    // =========================================================================
    // toEntity
    // =========================================================================

    @Nested
    @DisplayName("toEntity(ContractOrderCreateRequestDto)")
    class ToEntity {
        @Test
        @DisplayName("throws NullPointerException when request is null")
        void throwsNullPointerWhenRequestIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.toEntity(null));
        }

        @Test
        @DisplayName("returns non-null entity when request is valid")
        void returnsNonNullEntityForValidRequest() {
            ConhdrEntity result = mapper.toEntity(buildCreateRequest());

            assertNotNull(result);
        }

        @Test
        @DisplayName("maps contractNumber correctly")
        void mapsContractNumberCorrectly() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setContractNumber(500005);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals(500005, result.getContractNumber());
        }

        @Test
        @DisplayName("maps debtorCode correctly")
        void mapsDebtorCodeCorrectly() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setDebtorCode("NEWDEBTOR99");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("NEWDEBTOR99", result.getDebtorCode());
        }

        @Test
        @DisplayName("maps customerReference when non-null")
        void mapsCustomerReferenceWhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setCustomerReference("REF-NOTNULL");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("REF-NOTNULL", result.getCustomerReference());
        }

        @Test
        @DisplayName("maps customerReference as empty string when null")
        void mapsCustomerReferenceAsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setCustomerReference(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getCustomerReference());
        }

        @Test
        @DisplayName("maps contractDate when non-null")
        void mapsContractDateWhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            LocalDate date = LocalDate.of(2024, 5, 10);
            req.setContractDate(date);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals(date, result.getContractDate());
        }

        @Test
        @DisplayName("maps contractDate to today when null")
        void mapsContractDateToTodayWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setContractDate(null);
            LocalDate beforeCall = LocalDate.now();

            ConhdrEntity result = mapper.toEntity(req);

            LocalDate afterCall = LocalDate.now();
            assertNotNull(result.getContractDate());
            assert !result.getContractDate().isBefore(beforeCall);
            assert !result.getContractDate().isAfter(afterCall);
        }

        @Test
        @DisplayName("maps status correctly")
        void mapsStatusCorrectly() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setStatus("07");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("07", result.getStatus());
        }

        @Test
        @DisplayName("maps repCode correctly")
        void mapsRepCodeCorrectly() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setRepCode("R77");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("R77", result.getRepCode());
        }

        @Test
        @DisplayName("maps contractValue as BigDecimal when non-null")
        void mapsContractValueWhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setContractValue(1234.56);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals(new BigDecimal("1234.56"), result.getContractValue());
        }

        @Test
        @DisplayName("maps contractValue as BigDecimal.ZERO when null")
        void mapsContractValueAsZeroWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setContractValue(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals(BigDecimal.ZERO, result.getContractValue());
        }

        @Test
        @DisplayName("maps addressLine1 when non-null")
        void mapsAddressLine1WhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine1("10 New Street");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("10 New Street", result.getAddressLine1());
        }

        @Test
        @DisplayName("maps addressLine1 as empty string when null")
        void mapsAddressLine1AsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine1(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getAddressLine1());
        }

        @Test
        @DisplayName("maps addressLine2 when non-null")
        void mapsAddressLine2WhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine2("Apt 5");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("Apt 5", result.getAddressLine2());
        }

        @Test
        @DisplayName("maps addressLine2 as empty string when null")
        void mapsAddressLine2AsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine2(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getAddressLine2());
        }

        @Test
        @DisplayName("maps addressLine3 when non-null")
        void mapsAddressLine3WhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine3("District Seven");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("District Seven", result.getAddressLine3());
        }

        @Test
        @DisplayName("maps addressLine3 as empty string when null")
        void mapsAddressLine3AsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine3(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getAddressLine3());
        }

        @Test
        @DisplayName("maps addressLine4 when non-null")
        void mapsAddressLine4WhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine4("West Region");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("West Region", result.getAddressLine4());
        }

        @Test
        @DisplayName("maps addressLine4 as empty string when null")
        void mapsAddressLine4AsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setAddressLine4(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getAddressLine4());
        }

        @Test
        @DisplayName("maps postCode when non-null")
        void mapsPostCodeWhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setPostCode("EC2A 4NE");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("EC2A 4NE", result.getPostCode());
        }

        @Test
        @DisplayName("maps postCode as empty string when null")
        void mapsPostCodeAsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setPostCode(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getPostCode());
        }

        @Test
        @DisplayName("maps country when non-null")
        void mapsCountryWhenNonNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setCountry("AUS");

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("AUS", result.getCountry());
        }

        @Test
        @DisplayName("maps country as empty string when null")
        void mapsCountryAsEmptyStringWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setCountry(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getCountry());
        }

        @Test
        @DisplayName("maps all fields correctly from a fully populated request")
        void mapsAllFieldsFromFullyPopulatedRequest() {
            ContractOrderCreateRequestDto req = buildCreateRequest();

            ConhdrEntity result = mapper.toEntity(req);

            assertNotNull(result);
            assertEquals(300003, result.getContractNumber());
            assertEquals("DEBTOR003", result.getDebtorCode());
            assertEquals("CREATEREF", result.getCustomerReference());
            assertEquals(LocalDate.of(2024, 9, 1), result.getContractDate());
            assertEquals("03", result.getStatus());
            assertEquals("R03", result.getRepCode());
            assertEquals(new BigDecimal("55000.75"), result.getContractValue());
            assertEquals("456 Oak Avenue", result.getAddressLine1());
            assertEquals("Floor 2", result.getAddressLine2());
            assertEquals("Tech Quarter", result.getAddressLine3());
            assertEquals("Northside", result.getAddressLine4());
            assertEquals("XY99 8ZZ", result.getPostCode());
            assertEquals("IRL", result.getCountry());
        }

        @Test
        @DisplayName("maps all nullable fields as empty strings or zero when all are null")
        void mapsAllNullableFieldsToDefaultsWhenNull() {
            ContractOrderCreateRequestDto req = buildCreateRequest();
            req.setCustomerReference(null);
            req.setContractValue(null);
            req.setAddressLine1(null);
            req.setAddressLine2(null);
            req.setAddressLine3(null);
            req.setAddressLine4(null);
            req.setPostCode(null);
            req.setCountry(null);

            ConhdrEntity result = mapper.toEntity(req);

            assertEquals("", result.getCustomerReference());
            assertEquals(BigDecimal.ZERO, result.getContractValue());
            assertEquals("", result.getAddressLine1());
            assertEquals("", result.getAddressLine2());
            assertEquals("", result.getAddressLine3());
            assertEquals("", result.getAddressLine4());
            assertEquals("", result.getPostCode());
            assertEquals("", result.getCountry());
        }

        @Test
        @DisplayName("each call produces an independent entity instance")
        void eachCallProducesIndependentEntityInstance() {
            ContractOrderCreateRequestDto req = buildCreateRequest();

            ConhdrEntity result1 = mapper.toEntity(req);
            ConhdrEntity result2 = mapper.toEntity(req);

            assertNotNull(result1);
            assertNotNull(result2);
            assert result1 != result2;
            assertEquals(result1.getContractNumber(), result2.getContractNumber());
        }
    }

    // =========================================================================
    // applyUpdate
    // =========================================================================

    @Nested
    @DisplayName("applyUpdate(ContractOrderUpdateRequestDto, ConhdrEntity)")
    class ApplyUpdate {
        @Test
        @DisplayName("throws NullPointerException when request is null")
        void throwsNullPointerWhenRequestIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.applyUpdate(null, buildConhdrEntity()));
        }

        @Test
        @DisplayName("throws NullPointerException when entity is null")
        void throwsNullPointerWhenEntityIsNull() {
            assertThrows(NullPointerException.class, () -> mapper.applyUpdate(buildUpdateRequest(), null));
        }

        @Test
        @DisplayName("applies debtorCode correctly")
        void appliesDebtorCodeCorrectly() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setDebtorCode("UPDDBT001");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("UPDDBT001", entity.getDebtorCode());
        }

        @Test
        @DisplayName("applies customerReference when non-null")
        void appliesCustomerReferenceWhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setCustomerReference("UPDREF-001");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("UPDREF-001", entity.getCustomerReference());
        }

        @Test
        @DisplayName("applies customerReference as empty string when null")
        void appliesCustomerReferenceAsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setCustomerReference(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getCustomerReference());
        }

        @Test
        @DisplayName("applies contractDate correctly when non-null")
        void appliesContractDateWhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            LocalDate date = LocalDate.of(2025, 1, 15);
            req.setContractDate(date);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals(date, entity.getContractDate());
        }

        @Test
        @DisplayName("applies contractDate as null when request field is null")
        void appliesContractDateAsNullWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setContractDate(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertNull(entity.getContractDate());
        }

        @Test
        @DisplayName("applies status correctly")
        void appliesStatusCorrectly() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setStatus("08");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("08", entity.getStatus());
        }

        @Test
        @DisplayName("applies repCode correctly")
        void appliesRepCodeCorrectly() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setRepCode("R55");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("R55", entity.getRepCode());
        }

        @Test
        @DisplayName("applies contractValue as BigDecimal when non-null")
        void appliesContractValueWhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setContractValue(88888.88);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals(new BigDecimal("88888.88"), entity.getContractValue());
        }

        @Test
        @DisplayName("applies contractValue as BigDecimal.ZERO when null")
        void appliesContractValueAsZeroWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setContractValue(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals(BigDecimal.ZERO, entity.getContractValue());
        }

        @Test
        @DisplayName("applies addressLine1 when non-null")
        void appliesAddressLine1WhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine1("Updated Line 1");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("Updated Line 1", entity.getAddressLine1());
        }

        @Test
        @DisplayName("applies addressLine1 as empty string when null")
        void appliesAddressLine1AsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine1(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getAddressLine1());
        }

        @Test
        @DisplayName("applies addressLine2 when non-null")
        void appliesAddressLine2WhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine2("Updated Line 2");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("Updated Line 2", entity.getAddressLine2());
        }

        @Test
        @DisplayName("applies addressLine2 as empty string when null")
        void appliesAddressLine2AsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine2(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getAddressLine2());
        }

        @Test
        @DisplayName("applies addressLine3 when non-null")
        void appliesAddressLine3WhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine3("Updated Line 3");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("Updated Line 3", entity.getAddressLine3());
        }

        @Test
        @DisplayName("applies addressLine3 as empty string when null")
        void appliesAddressLine3AsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine3(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getAddressLine3());
        }

        @Test
        @DisplayName("applies addressLine4 when non-null")
        void appliesAddressLine4WhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine4("Updated Line 4");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("Updated Line 4", entity.getAddressLine4());
        }

        @Test
        @DisplayName("applies addressLine4 as empty string when null")
        void appliesAddressLine4AsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setAddressLine4(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getAddressLine4());
        }

        @Test
        @DisplayName("applies postCode when non-null")
        void appliesPostCodeWhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setPostCode("SW1A 1AA");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("SW1A 1AA", entity.getPostCode());
        }

        @Test
        @DisplayName("applies postCode as empty string when null")
        void appliesPostCodeAsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setPostCode(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getPostCode());
        }

        @Test
        @DisplayName("applies country when non-null")
        void appliesCountryWhenNonNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setCountry("NZL");
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("NZL", entity.getCountry());
        }

        @Test
        @DisplayName("applies country as empty string when null")
        void appliesCountryAsEmptyStringWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setCountry(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getCountry());
        }

        @Test
        @DisplayName("does not change contractNumber on the entity")
        void doesNotChangeContractNumber() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractNumber(777777);

            mapper.applyUpdate(req, entity);

            assertEquals(777777, entity.getContractNumber());
        }

        @Test
        @DisplayName("applies all fields correctly from a fully populated request")
        void appliesAllFieldsFromFullyPopulatedRequest() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            ConhdrEntity entity = buildConhdrEntity();
            entity.setContractNumber(111111);

            mapper.applyUpdate(req, entity);

            // contractNumber must remain unchanged
            assertEquals(111111, entity.getContractNumber());
            assertEquals("DEBTOR004", entity.getDebtorCode());
            assertEquals("UPDATEREF", entity.getCustomerReference());
            assertEquals(LocalDate.of(2024, 11, 30), entity.getContractDate());
            assertEquals("04", entity.getStatus());
            assertEquals("R04", entity.getRepCode());
            assertEquals(new BigDecimal("72000.0"), entity.getContractValue());
            assertEquals("789 Pine Road", entity.getAddressLine1());
            assertEquals("Block C", entity.getAddressLine2());
            assertEquals("Enterprise Estate", entity.getAddressLine3());
            assertEquals("Southgate", entity.getAddressLine4());
            assertEquals("PQ10 5WW", entity.getPostCode());
            assertEquals("USA", entity.getCountry());
        }

        @Test
        @DisplayName("applies all nullable fields as empty strings or zero when all are null")
        void appliesAllNullableFieldsToDefaultsWhenNull() {
            ContractOrderUpdateRequestDto req = buildUpdateRequest();
            req.setCustomerReference(null);
            req.setContractValue(null);
            req.setAddressLine1(null);
            req.setAddressLine2(null);
            req.setAddressLine3(null);
            req.setAddressLine4(null);
            req.setPostCode(null);
            req.setCountry(null);
            ConhdrEntity entity = buildConhdrEntity();

            mapper.applyUpdate(req, entity);

            assertEquals("", entity.getCustomerReference());
            assertEquals(BigDecimal.ZERO, entity.getContractValue());
            assertEquals("", entity.getAddressLine1());
            assertEquals("", entity.getAddressLine2());
            assertEquals("", entity.getAddressLine3());
            assertEquals("", entity.getAddressLine4());
            assertEquals("", entity.getPostCode());
            assertEquals("", entity.getCountry());
        }
    }
}
