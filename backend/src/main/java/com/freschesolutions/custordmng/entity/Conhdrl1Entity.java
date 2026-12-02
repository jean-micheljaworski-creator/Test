package com.freschesolutions.custordmng.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity for CONHDRL1 - LOGICAL FILE ENTITY
 *
 * IMPORTANT: This entity represents a Logical File that points to the underlying physical table.
 * Logical file name: 'CONHDRL1'
 * Order by: XWBCCD ASC, XWORDN ASC
 * Any query on this entity that returns multiple rows MUST include an ORDER BY clause as defined by the logical file access path.
 *
 * This ensures data is returned in the correct sequence as defined by the logical file access path.
 */
@Entity
@DynamicUpdate
@Table(name = "CONHDR")
@Getter
@Setter
@NoArgsConstructor
@IdClass(Conhdrl1EntityId.class)
public class Conhdrl1Entity {

    @Id
    @Column(name = "XWORDN", precision = 6, scale = 0, nullable = false)
    private Integer contractNumber;

    @Id
    @Column(name = "XWBCCD", length = 11, nullable = false)
    private String debtorCode;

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
