package com.freschesolutions.custordmng.mapper.customer;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.freschesolutions.custordmng.dto.customer.CustomerCreateRequestDto;
import com.freschesolutions.custordmng.dto.customer.CustomerUpdateRequestDto;
import com.freschesolutions.custordmng.entity.CustsEntity;

@Component
public class CustomerEntityMapper {

    private static final Logger log = LoggerFactory.getLogger(CustomerEntityMapper.class);

    /**
     * Creates a brand-new CustsEntity from the add-mode request DTO.
     * Statistics/history fields are left at their entity initializer defaults (equivalent of CLEAR CUSTSR).
     */
    public CustsEntity toNewEntity(CustomerCreateRequestDto dto) {
        CustsEntity entity = new CustsEntity();

        entity.setCustomerCode(dto.getCustomerCode());
        entity.setName(dto.getName());
        entity.setStatementAccountCode(dto.getStatementAccountCode());
        entity.setRelatedAccountCode(dto.getRelatedAccountCode());
        entity.setTaxRegistration(dto.getTaxRegistration());
        entity.setBankNumber(dto.getBankNumber() != null ? dto.getBankNumber() : 0);
        entity.setBankAccountNumber(dto.getBankAccountNumber() != null ? dto.getBankAccountNumber() : 0L);
        entity.setForexCode(dto.getForexCode());
        entity.setCustomerGroupCode(dto.getCustomerGroupCode());
        entity.setRepCode(dto.getRepCode());
        entity.setDistributorCode(dto.getDistributorCode());
        entity.setTermsCode(dto.getTermsCode());
        entity.setCreditLimit(
                dto.getCreditLimit() != null ? BigDecimal.valueOf(dto.getCreditLimit()) : BigDecimal.ZERO);
        entity.setSettlementDiscountCode(dto.getSettlementDiscountCode());
        entity.setInterestCode(dto.getInterestCode());
        entity.setCreditGuarantee(dto.getCreditGuarantee());
        entity.setBackOrderStatus(dto.getBackOrderStatus());
        entity.setLanguageCode(dto.getLanguageCode());

        // Temporal fields — defensive null check; dateLoaded defaults to today (mirrors ZWBPD0 = %date())
        entity.setDateLoaded(dto.getDateLoaded() != null ? dto.getDateLoaded() : LocalDate.now());
        entity.setModifiedDate(LocalDate.now());
        entity.setLastSaleDate(dto.getLastSaleDate() != null ? dto.getLastSaleDate() : null);

        return entity;
    }

    /**
     * Applies update-mode changes to an existing CustsEntity (loaded from the repository before this
     * method is called). Does NOT modify customerCode. Sets modifiedDate to LocalDate.now()
     * unconditionally (mirrors XWBAD0 = %date() in CHGREC).
     */
    public void applyUpdateToEntity(CustomerUpdateRequestDto dto, CustsEntity entity) {
        entity.setName(dto.getName());
        entity.setStatementAccountCode(dto.getStatementAccountCode());
        entity.setRelatedAccountCode(dto.getRelatedAccountCode());
        entity.setTaxRegistration(dto.getTaxRegistration());
        entity.setBankNumber(dto.getBankNumber() != null ? dto.getBankNumber() : 0);
        entity.setBankAccountNumber(dto.getBankAccountNumber() != null ? dto.getBankAccountNumber() : 0L);
        entity.setForexCode(dto.getForexCode());
        entity.setCustomerGroupCode(dto.getCustomerGroupCode());
        entity.setRepCode(dto.getRepCode());
        entity.setDistributorCode(dto.getDistributorCode());
        entity.setTermsCode(dto.getTermsCode());
        entity.setCreditLimit(
                dto.getCreditLimit() != null ? BigDecimal.valueOf(dto.getCreditLimit()) : BigDecimal.ZERO);
        entity.setSettlementDiscountCode(dto.getSettlementDiscountCode());
        entity.setInterestCode(dto.getInterestCode());
        entity.setCreditGuarantee(dto.getCreditGuarantee());
        entity.setBackOrderStatus(dto.getBackOrderStatus());
        entity.setLanguageCode(dto.getLanguageCode());

        // Temporal fields — preserve stored value if not supplied
        entity.setDateLoaded(dto.getDateLoaded() != null ? dto.getDateLoaded() : entity.getDateLoaded());
        // Always forced to today — never use the DTO's value (enforced system timestamp from legacy program)
        entity.setModifiedDate(LocalDate.now());
        entity.setLastSaleDate(dto.getLastSaleDate() != null ? dto.getLastSaleDate() : entity.getLastSaleDate());
    }
}
