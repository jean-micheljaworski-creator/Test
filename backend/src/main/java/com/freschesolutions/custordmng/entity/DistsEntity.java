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
@Table(name = "DISTS")
@Getter
@Setter
@NoArgsConstructor
public class DistsEntity {

    @Id
    @Column(name = "DSDCDE", length = 2, nullable = false)
    private String distributionCode;

    @Column(name = "DNAME", length = 34, nullable = false)
    private String description = "";
}
