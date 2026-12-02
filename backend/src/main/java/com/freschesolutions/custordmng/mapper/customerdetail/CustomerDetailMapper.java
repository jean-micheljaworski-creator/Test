package com.freschesolutions.custordmng.mapper.customerdetail;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailDto;
import com.freschesolutions.custordmng.dto.customerdetail.CustomerDetailUpdateRequestDto;
import com.freschesolutions.custordmng.entity.CustsEntity;

@Component
public class CustomerDetailMapper {

    private static final Logger log = LoggerFactory.getLogger(CustomerDetailMapper.class);

    /**
     * Maps a CustsEntity plus resolved reference descriptions to a CustomerDetailDto.
     *
     * @param entity              the loaded CustsEntity (never null at call site)
     * @param customerGroupDescription resolved description from CusgrpEntity (may be null if group not found or blank)
     * @param salespersonName     resolved name from SlmenEntity (may be null if not found)
     * @param distributorName     resolved name from DistsEntity (may be null if not found)
     * @return fully populated CustomerDetailDto
     */
    public CustomerDetailDto toDto(
            CustsEntity entity, String customerGroupDescription, String salespersonName, String distributorName) {
        CustomerDetailDto dto = new CustomerDetailDto();

        // Identification fields — all String, nullable=false, never null
        dto.setCustomerCode(entity.getCustomerCode());
        dto.setName(entity.getName());
        dto.setStatementAccountCode(entity.getStatementAccountCode());
        dto.setRelatedAccountCode(entity.getRelatedAccountCode());
        dto.setTaxRegistration(entity.getTaxRegistration());
        dto.setForexCode(entity.getForexCode());
        dto.setCustomerGroupCode(entity.getCustomerGroupCode());
        dto.setRepCode(entity.getRepCode());
        dto.setDistributorCode(entity.getDistributorCode());

        // Numeric identification fields — nullable=false with defaults, never null
        dto.setBankNumber(entity.getBankNumber());
        dto.setBankAccountNumber(entity.getBankAccountNumber());

        // Resolved descriptions from reference tables (may be null — caller controls)
        dto.setCustomerGroupDescription(customerGroupDescription);
        dto.setSalespersonName(salespersonName);
        dto.setDistributorName(distributorName);

        // Balance/sales panel String fields — nullable=false, never null
        dto.setTermsCode(entity.getTermsCode());
        dto.setSettlementDiscountCode(entity.getSettlementDiscountCode());
        dto.setInterestCode(entity.getInterestCode());
        dto.setCreditGuarantee(entity.getCreditGuarantee());
        dto.setBackOrderStatus(entity.getBackOrderStatus());
        dto.setLanguageCode(entity.getLanguageCode());

        // Date fields — nullable=false in @Column but temporal converter returns null for IBM i zero-values
        // Defensive null check required for each LocalDate field
        dto.setDateLoaded(entity.getDateLoaded() != null ? entity.getDateLoaded() : null);
        dto.setModifiedDate(entity.getModifiedDate() != null ? entity.getModifiedDate() : null);
        dto.setLastSaleDate(entity.getLastSaleDate() != null ? entity.getLastSaleDate() : null);
        dto.setLastPaymentDate(entity.getLastPaymentDate() != null ? entity.getLastPaymentDate() : null);
        dto.setLastStatementDate(entity.getLastStatementDate() != null ? entity.getLastStatementDate() : null);

        // BigDecimal financial fields — nullable=false with BigDecimal.ZERO defaults, convert to Double
        dto.setCreditLimit(entity.getCreditLimit().doubleValue());
        dto.setBalance(entity.getBalance().doubleValue());
        dto.setLastSaleAmount(entity.getLastSaleAmount().doubleValue());
        dto.setLastPaymentAmount(entity.getLastPaymentAmount().doubleValue());
        dto.setCurrentPaymentAmount(entity.getCurrentPaymentAmount().doubleValue());
        dto.setCurrentClaimAmount(entity.getCurrentClaimAmount().doubleValue());
        dto.setCurrentSalesAmount(entity.getCurrentSalesAmount().doubleValue());
        dto.setCurrentCostAmount(entity.getCurrentCostAmount().doubleValue());
        dto.setYearToDateSalesAmount(entity.getYearToDateSalesAmount().doubleValue());
        dto.setLastYearSalesAmount(entity.getLastYearSalesAmount().doubleValue());
        dto.setCurrentAmount(entity.getCurrentAmount().doubleValue());
        dto.setAgeing030DaysAmount(entity.getAgeing030DaysAmount().doubleValue());
        dto.setAgeing060DaysAmount(entity.getAgeing060DaysAmount().doubleValue());
        dto.setAgeing090DaysAmount(entity.getAgeing090DaysAmount().doubleValue());
        dto.setAgeing120DaysAmount(entity.getAgeing120DaysAmount().doubleValue());
        dto.setAgeing150DaysAmount(entity.getAgeing150DaysAmount().doubleValue());
        dto.setAgeing180DaysAmount(entity.getAgeing180DaysAmount().doubleValue());

        // Prospect/customer link — nullable=false with default=0, never null
        dto.setProspectNumber(entity.getProspectNumber());

        return dto;
    }

    /**
     * Applies all user-editable fields from a CustomerDetailUpdateRequestDto onto an
     * existing CustsEntity instance. The entity's @Id (customerCode) is never touched.
     * Null-to-entity assignments are allowed — the framework's AttributeConverter handles them.
     *
     * @param dto    request body with all editable fields from both panels
     * @param entity the existing entity to mutate in place
     */
    public void applyUpdateToEntity(CustomerDetailUpdateRequestDto dto, CustsEntity entity) {
        // Identification panel fields
        entity.setName(dto.getName());
        entity.setStatementAccountCode(dto.getStatementAccountCode() != null ? dto.getStatementAccountCode() : "");
        entity.setRelatedAccountCode(dto.getRelatedAccountCode() != null ? dto.getRelatedAccountCode() : "");
        entity.setTaxRegistration(dto.getTaxRegistration() != null ? dto.getTaxRegistration() : "");
        entity.setBankNumber(dto.getBankNumber() != null ? dto.getBankNumber() : 0);
        entity.setBankAccountNumber(dto.getBankAccountNumber() != null ? dto.getBankAccountNumber() : 0L);
        entity.setForexCode(dto.getForexCode() != null ? dto.getForexCode() : "");
        entity.setCustomerGroupCode(dto.getCustomerGroupCode() != null ? dto.getCustomerGroupCode() : "");
        entity.setRepCode(dto.getRepCode());
        entity.setDistributorCode(dto.getDistributorCode());

        // Balance/sales panel fields
        entity.setTermsCode(dto.getTermsCode() != null ? dto.getTermsCode() : "");
        entity.setCreditLimit(
                dto.getCreditLimit() != null ? BigDecimal.valueOf(dto.getCreditLimit()) : BigDecimal.ZERO);
        entity.setSettlementDiscountCode(
                dto.getSettlementDiscountCode() != null ? dto.getSettlementDiscountCode() : "");
        entity.setInterestCode(dto.getInterestCode() != null ? dto.getInterestCode() : "");
        entity.setCreditGuarantee(dto.getCreditGuarantee() != null ? dto.getCreditGuarantee() : "");
        entity.setBackOrderStatus(dto.getBackOrderStatus() != null ? dto.getBackOrderStatus() : "");
        entity.setLanguageCode(dto.getLanguageCode() != null ? dto.getLanguageCode() : "");

        // Date fields — null is valid; JPA converter handles the null-to-IBM-i-zero mapping
        entity.setDateLoaded(dto.getDateLoaded());
        entity.setModifiedDate(dto.getModifiedDate());
        entity.setLastSaleDate(dto.getLastSaleDate());
        entity.setLastPaymentDate(dto.getLastPaymentDate());
        entity.setLastStatementDate(dto.getLastStatementDate());

        // Financial fields — null maps to ZERO as the entity default
        entity.setBalance(dto.getBalance() != null ? BigDecimal.valueOf(dto.getBalance()) : BigDecimal.ZERO);
        entity.setProspectNumber(dto.getProspectNumber());
        entity.setLastSaleAmount(
                dto.getLastSaleAmount() != null ? BigDecimal.valueOf(dto.getLastSaleAmount()) : BigDecimal.ZERO);
        entity.setLastPaymentAmount(
                dto.getLastPaymentAmount() != null ? BigDecimal.valueOf(dto.getLastPaymentAmount()) : BigDecimal.ZERO);
        entity.setCurrentPaymentAmount(
                dto.getCurrentPaymentAmount() != null
                        ? BigDecimal.valueOf(dto.getCurrentPaymentAmount())
                        : BigDecimal.ZERO);
        entity.setCurrentClaimAmount(
                dto.getCurrentClaimAmount() != null
                        ? BigDecimal.valueOf(dto.getCurrentClaimAmount())
                        : BigDecimal.ZERO);
        entity.setCurrentSalesAmount(
                dto.getCurrentSalesAmount() != null
                        ? BigDecimal.valueOf(dto.getCurrentSalesAmount())
                        : BigDecimal.ZERO);
        entity.setCurrentCostAmount(
                dto.getCurrentCostAmount() != null ? BigDecimal.valueOf(dto.getCurrentCostAmount()) : BigDecimal.ZERO);
        entity.setYearToDateSalesAmount(
                dto.getYearToDateSalesAmount() != null
                        ? BigDecimal.valueOf(dto.getYearToDateSalesAmount())
                        : BigDecimal.ZERO);
        entity.setLastYearSalesAmount(
                dto.getLastYearSalesAmount() != null
                        ? BigDecimal.valueOf(dto.getLastYearSalesAmount())
                        : BigDecimal.ZERO);
        entity.setCurrentAmount(
                dto.getCurrentAmount() != null ? BigDecimal.valueOf(dto.getCurrentAmount()) : BigDecimal.ZERO);
        entity.setAgeing030DaysAmount(
                dto.getAgeing030DaysAmount() != null
                        ? BigDecimal.valueOf(dto.getAgeing030DaysAmount())
                        : BigDecimal.ZERO);
        entity.setAgeing060DaysAmount(
                dto.getAgeing060DaysAmount() != null
                        ? BigDecimal.valueOf(dto.getAgeing060DaysAmount())
                        : BigDecimal.ZERO);
        entity.setAgeing090DaysAmount(
                dto.getAgeing090DaysAmount() != null
                        ? BigDecimal.valueOf(dto.getAgeing090DaysAmount())
                        : BigDecimal.ZERO);
        entity.setAgeing120DaysAmount(
                dto.getAgeing120DaysAmount() != null
                        ? BigDecimal.valueOf(dto.getAgeing120DaysAmount())
                        : BigDecimal.ZERO);
        entity.setAgeing150DaysAmount(
                dto.getAgeing150DaysAmount() != null
                        ? BigDecimal.valueOf(dto.getAgeing150DaysAmount())
                        : BigDecimal.ZERO);
        entity.setAgeing180DaysAmount(
                dto.getAgeing180DaysAmount() != null
                        ? BigDecimal.valueOf(dto.getAgeing180DaysAmount())
                        : BigDecimal.ZERO);
    }
}
