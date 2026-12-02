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

/**
 * IMPORTANT: If you notice duplicate/missing rows reading this entity, or errors updating
 * it, this may be why — this file's key (XWORDN) might not be enough to
 * tell every row apart. File CONHDRL1, reading the same table, uses a
 * longer key that also includes: XWBCCD.
 *
 * Do NOT add these columns to the key without checking the legacy source first: if any
 * of them is ever changed on an existing row (not just set once at creation), adding it
 * will break updates/lookups instead of fixing anything. Treat them as a lead to verify,
 * not a confirmed answer.
 */
@Entity
@DynamicUpdate
@Table(name = "CONHDR")
@Getter
@Setter
@NoArgsConstructor
public class ConhdrEntity {

    @Id
    @Column(name = "XWORDN", precision = 6, scale = 0, nullable = false)
    private Integer contractNumber;

    @Column(name = "XWBCCD", length = 11, nullable = false)
    private String debtorCode = "";

    @Column(name = "XWCREF", length = 20, nullable = false)
    private String customerReference = "";

    @Column(name = "XWDLDT", nullable = false)
    private LocalDate contractDate;

    @Column(name = "XWSTAT", length = 2, nullable = false)
    private String status = "";

    @Column(name = "PERSON", length = 3, nullable = false)
    private String repCode = "";

    @Column(name = "XWTAMT", precision = 13, scale = 2, nullable = false)
    private BigDecimal contractValue = BigDecimal.ZERO;

    @Column(name = "XWADD1", length = 40, nullable = false)
    private String addressLine1 = "";

    @Column(name = "XWADD2", length = 40, nullable = false)
    private String addressLine2 = "";

    @Column(name = "XWADD3", length = 40, nullable = false)
    private String addressLine3 = "";

    @Column(name = "XWADD4", length = 40, nullable = false)
    private String addressLine4 = "";

    @Column(name = "XWPCDE", length = 10, nullable = false)
    private String postCode = "";

    @Column(name = "XWCNTR", length = 3, nullable = false)
    private String country = "";
}
