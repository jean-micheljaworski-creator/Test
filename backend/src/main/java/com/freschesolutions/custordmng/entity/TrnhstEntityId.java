package com.freschesolutions.custordmng.entity;

import java.io.Serializable;
import java.time.LocalDate;

import lombok.Data;

@Data
public class TrnhstEntityId implements Serializable {

    private Integer periodRaw;
    private LocalDate transactionHistoryDate;
    private Long transactionHistorySequence;
}
