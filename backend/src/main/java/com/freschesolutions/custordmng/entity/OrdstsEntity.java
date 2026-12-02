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
@Table(name = "ORDSTS")
@Getter
@Setter
@NoArgsConstructor
public class OrdstsEntity {

    @Id
    @Column(name = "XWSTAT", length = 2, nullable = false)
    private String statusCode;

    @Column(name = "XWSDSC", length = 20, nullable = false)
    private String description = "";
}
