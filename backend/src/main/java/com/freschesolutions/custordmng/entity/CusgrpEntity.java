package com.freschesolutions.custordmng.entity;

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
@Table(name = "CUSGRP")
@Getter
@Setter
@NoArgsConstructor
public class CusgrpEntity {

    @Id
    @Column(name = "XWBNCD", length = 2, nullable = false)
    private String customerGroupCode;

    @Column(name = "XWKHTX", length = 40, nullable = false)
    private String description = "";
}
