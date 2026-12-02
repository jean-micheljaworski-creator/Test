package com.freschesolutions.custordmng.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.DynamicUpdate;

import com.freschesolutions.custordmng.converter.db.IntegerYYMMDDToLocalDateConverter;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entity for CUSFL3 - LOGICAL FILE ENTITY
 *
 * IMPORTANT: This entity represents a Logical File that points to the underlying physical table.
 * Logical file name: 'CUSFL3'
 * Order by: CUSNO ASC
 * Any query on this entity that returns multiple rows MUST include an ORDER BY clause as defined by the logical file access path.
 *
 * This ensures data is returned in the correct sequence as defined by the logical file access path.
 */
@Entity
@DynamicUpdate
@Table(name = "CUSF")
@Getter
@Setter
@NoArgsConstructor
public class Cusfl3Entity {

    @Column(name = "CNAME", length = 34, nullable = false)
    private String companyName = "";

    @Column(name = "DSDCDE", length = 2, nullable = false)
    private String distributorCode = "";

    @Column(name = "STATUS", length = 1, nullable = false)
    private String status = "";

    @Column(name = "TELNO", length = 17, nullable = false)
    private String phoneNumber = "";

    @Column(name = "EXTN", length = 6, nullable = false)
    private String phoneExtension = "";

    @Convert(converter = IntegerYYMMDDToLocalDateConverter.class)
    @Column(name = "LCTDAT", nullable = false)
    private LocalDate lastContactDate;

    @Convert(converter = IntegerYYMMDDToLocalDateConverter.class)
    @Column(name = "APDATE", nullable = false)
    private LocalDate nextContactDate;

    @Column(name = "USERNM", length = 34, nullable = false)
    private String contactName = "";

    @Column(name = "SALUT", length = 34, nullable = false)
    private String salutation = "";

    @Column(name = "JTITLE", length = 34, nullable = false)
    private String jobTitle = "";

    @Column(name = "FAXNO", length = 15, nullable = false)
    private String faxNumber = "";

    @Column(name = "EMAIL", length = 40, nullable = false)
    private String emailAddress = "";

    @Column(name = "WEBSIT", length = 40, nullable = false)
    private String website = "";

    @Column(name = "ADD1", length = 34, nullable = false)
    private String addressLine1 = "";

    @Column(name = "ADD2", length = 34, nullable = false)
    private String addressLine2 = "";

    @Column(name = "ADD3", length = 34, nullable = false)
    private String addressLine3 = "";

    @Column(name = "ADD4", length = 34, nullable = false)
    private String addressLine4 = "";

    @Column(name = "CNTRY", length = 25, nullable = false)
    private String country = "";

    @Column(name = "PSCD", length = 8, nullable = false)
    private String postCode = "";

    @Id
    @Column(name = "CUSNO", precision = 5, scale = 0, nullable = false)
    private Integer customerNumber;

    @Column(name = "CMMNT1", length = 40, nullable = false)
    private String commentLine1 = "";

    @Column(name = "CMMNT2", length = 40, nullable = false)
    private String commentLine2 = "";

    @Column(name = "CMMNT3", length = 40, nullable = false)
    private String commentLine3 = "";

    @Column(name = "DOCRCD", length = 3, nullable = false)
    private String documentSent = "";

    @Column(name = "DOC2", length = 3, nullable = false)
    private String literatureSent2 = "";

    @Column(name = "DOC3", length = 3, nullable = false)
    private String literatureSent3 = "";

    @Column(name = "DOC4", length = 3, nullable = false)
    private String literatureSent4 = "";

    @Column(name = "DOC5", length = 3, nullable = false)
    private String literatureSent5 = "";

    @Column(name = "DOC6", length = 3, nullable = false)
    private String literatureSent6 = "";

    @Column(name = "OLDMCH", length = 2, nullable = false)
    private String machineName = "";

    @Column(name = "PRPCDE", length = 2, nullable = false)
    private String productCode = "";

    @Column(name = "LSLCDE", length = 2, nullable = false)
    private String originalListCode = "";

    @Column(name = "PREFIX", length = 5, nullable = false)
    private String documentPrefix = "";

    @Column(name = "LLETSQ", precision = 3, scale = 0, nullable = false)
    private Integer lastLetterNumber = 0;

    @Column(name = "SPREQ", length = 40, nullable = false)
    private String specialRequirements = "";

    @Column(name = "RISC", length = 1, nullable = false)
    private String ciscRiscIndicator = "";

    @Column(name = "ALTTEL", length = 17, nullable = false)
    private String alternatePhoneNumber1 = "";

    @Column(name = "ALTTL2", length = 17, nullable = false)
    private String alternatePhoneNumber2 = "";

    @Column(name = "SINIT", length = 3, nullable = false)
    private String salespersonInitials = "";

    @Column(name = "VERYFD", length = 1, nullable = false)
    private String verified = "";

    @Column(name = "VINIT", length = 3, nullable = false)
    private String verifiedBy = "";

    @Convert(converter = IntegerYYMMDDToLocalDateConverter.class)
    @Column(name = "VFDATE", nullable = false)
    private LocalDate verificationDate;

    @Column(name = "CRTNAM", length = 10, nullable = false)
    private String createdBy = "";

    @Convert(converter = IntegerYYMMDDToLocalDateConverter.class)
    @Column(name = "CRTDAT", nullable = false)
    private LocalDate createdDate;

    @Column(name = "UPDNAM", length = 10, nullable = false)
    private String modifiedBy = "";

    @Convert(converter = IntegerYYMMDDToLocalDateConverter.class)
    @Column(name = "UPDDAT", nullable = false)
    private LocalDate modifiedDate;

    @Column(name = "ORG", precision = 5, scale = 0, nullable = false)
    private Integer organisation = 0;
}
