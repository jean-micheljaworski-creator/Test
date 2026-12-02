package com.freschesolutions.custordmng.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DynamicUpdate
@Table(name = "CUSTS")
@Getter
@Setter
@NoArgsConstructor
public class CustsEntity {

    @Id
    @Column(name = "XWBCCD", length = 11, nullable = false)
    private String customerCode;

    @Column(name = "XWG4TX", length = 40, nullable = false)
    private String name = "";

    @Column(name = "XWB2CD", length = 11, nullable = false)
    private String statementAccountCode = "";

    @Column(name = "XWB3CD", length = 11, nullable = false)
    private String relatedAccountCode = "";

    @Column(name = "XWHITX", length = 15, nullable = false)
    private String taxRegistration = "";

    @Column(name = "XWE0NB", precision = 9, scale = 0, nullable = false)
    private Integer bankNumber = 0;

    @Column(name = "XWJUN0", precision = 15, scale = 0, nullable = false)
    private Long bankAccountNumber = 0L;

    @Column(name = "XWDVCD", length = 3, nullable = false)
    private String forexCode = "";

    @Column(name = "XWBNCD", length = 2, nullable = false)
    private String customerGroupCode = "";

    @Column(name = "PERSON", length = 3, nullable = false)
    private String repCode = "";

    @Column(name = "DSDCDE", length = 2, nullable = false)
    private String distributorCode = "";

    @Column(name = "XWBTCD", length = 3, nullable = false)
    private String termsCode = "";

    @Column(name = "XWGIVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal creditLimit = BigDecimal.ZERO;

    @Column(name = "XWAOCD", length = 3, nullable = false)
    private String settlementDiscountCode = "";

    @Column(name = "XWBBCD", length = 3, nullable = false)
    private String interestCode = "";

    @Column(name = "XWG4T0", length = 10, nullable = false)
    private String creditGuarantee = "";

    @Column(name = "XWC7ST", length = 1, nullable = false)
    private String backOrderStatus = "";

    @Column(name = "XWDAST", length = 1, nullable = false)
    private String languageCode = "";

    @Column(name = "XWBPD0", nullable = false)
    private LocalDate dateLoaded;

    @Column(name = "XWBAD0", nullable = false)
    private LocalDate modifiedDate;

    @Column(name = "XWARDT", nullable = false)
    private LocalDate lastSaleDate;

    @Column(name = "XWF0VA", precision = 15, scale = 2, nullable = false)
    private BigDecimal lastSaleAmount = BigDecimal.ZERO;

    @Column(name = "XWASDT", nullable = false)
    private LocalDate lastPaymentDate;

    @Column(name = "XWF0V0", precision = 15, scale = 2, nullable = false)
    private BigDecimal lastPaymentAmount = BigDecimal.ZERO;

    @Column(name = "XWBQDT", nullable = false)
    private LocalDate lastStatementDate;

    @Column(name = "XWF1VA", precision = 15, scale = 2, nullable = false)
    private BigDecimal currentPaymentAmount = BigDecimal.ZERO;

    @Column(name = "XWF1V0", precision = 15, scale = 2, nullable = false)
    private BigDecimal currentClaimAmount = BigDecimal.ZERO;

    @Column(name = "XWF2VA", precision = 15, scale = 2, nullable = false)
    private BigDecimal currentSalesAmount = BigDecimal.ZERO;

    @Column(name = "XWF3VA", precision = 15, scale = 2, nullable = false)
    private BigDecimal currentCostAmount = BigDecimal.ZERO;

    @Column(name = "XWF4VA", precision = 15, scale = 2, nullable = false)
    private BigDecimal yearToDateSalesAmount = BigDecimal.ZERO;

    @Column(name = "XWF6VA", precision = 15, scale = 2, nullable = false)
    private BigDecimal lastYearSalesAmount = BigDecimal.ZERO;

    @Column(name = "XWIDV0", precision = 15, scale = 2, nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "XWGAVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal currentAmount = BigDecimal.ZERO;

    @Column(name = "XWGBVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal ageing030DaysAmount = BigDecimal.ZERO;

    @Column(name = "XWGCVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal ageing060DaysAmount = BigDecimal.ZERO;

    @Column(name = "XWGDVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal ageing090DaysAmount = BigDecimal.ZERO;

    @Column(name = "XWGEVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal ageing120DaysAmount = BigDecimal.ZERO;

    @Column(name = "XWGFVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal ageing150DaysAmount = BigDecimal.ZERO;

    @Column(name = "XWGGVA", precision = 15, scale = 2, nullable = false)
    private BigDecimal ageing180DaysAmount = BigDecimal.ZERO;

    @Column(name = "CUSNO", precision = 5, scale = 0, nullable = false)
    private Integer prospectNumber = 0;
}
