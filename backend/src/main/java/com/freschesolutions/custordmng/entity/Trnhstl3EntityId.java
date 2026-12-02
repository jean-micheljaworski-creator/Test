package com.freschesolutions.custordmng.entity;

import java.io.Serializable;

import lombok.Data;

@Data
public class Trnhstl3EntityId implements Serializable {

    private String debtorCode;
    private Integer periodRaw;
    private String transactionCode;
}
