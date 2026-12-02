package com.freschesolutions.custordmng.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

import com.freschesolutions.custordmng.converter.db.IntegerYYYYMMToYearMonthConverter;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity for TRNHSTL3 - LOGICAL FILE ENTITY
 *
 * IMPORTANT: This entity represents a Logical File that points to the underlying physical table.
 * Logical file name: 'TRNHSTL3'
 * Order by: XWBCCD ASC, XWE4NB ASC, XWRICD ASC
 * Any query on this entity that returns multiple rows MUST include an ORDER BY clause as defined by the logical file access path.
 *
 * This ensures data is returned in the correct sequence as defined by the logical file access path.
 */
@Entity
@DynamicUpdate
@Table(name = "TRNHST")
@Getter
@Setter
@NoArgsConstructor
@IdClass(Trnhstl3EntityId.class)
public class Trnhstl3Entity {

    @Id // Raw field for key - JPA uses this
    @Column(name = "XWE4NB", nullable = false)
    private Integer periodRaw;

    // Converted field for application - read-only
    @Column(name = "XWE4NB", insertable = false, updatable = false)
    @Convert(converter = IntegerYYYYMMToYearMonthConverter.class)
    private YearMonth period;

    @Column(name = "XWDLDT", nullable = false)
    private LocalDate transactionHistoryDate;

    @Column(name = "XWC8DT", precision = 11, scale = 0, nullable = false)
    private Long transactionHistorySequence = 0L;

    @Id
    @Column(name = "XWBCCD", length = 11, nullable = false)
    private String debtorCode;

    @Column(name = "XWBNCD", length = 2, nullable = false)
    private String debtorGroupCode = "";

    @Column(name = "XWBDCD", length = 3, nullable = false)
    private String deliveryAreaCode = "";

    @Column(name = "PERSON", length = 3, nullable = false)
    private String repCode = "";

    @Column(name = "XWAACS", length = 11, nullable = false)
    private String storeCode = "";

    @Column(name = "XWABCD", length = 20, nullable = false)
    private String productCode = "";

    @Column(name = "XWAGCD", length = 2, nullable = false)
    private String stockGroup1Code = "";

    @Column(name = "XWAHCD", length = 2, nullable = false)
    private String stockGroup2Code = "";

    @Column(name = "XWAICD", length = 2, nullable = false)
    private String stockGroup3Code = "";

    @Column(name = "XWT8TX", length = 15, nullable = false)
    private String documentReference = "";

    @Column(name = "XWORDN", precision = 6, scale = 0, nullable = false)
    private Integer contractNumber = 0;

    @Id
    @Column(name = "XWRICD", length = 3, nullable = false)
    private String transactionCode;

    @Column(name = "XWA5QT", precision = 9, scale = 2, nullable = false)
    private BigDecimal quantity = BigDecimal.ZERO;

    @Column(name = "XWVALU", precision = 13, scale = 2, nullable = false)
    private BigDecimal value = BigDecimal.ZERO;
}
