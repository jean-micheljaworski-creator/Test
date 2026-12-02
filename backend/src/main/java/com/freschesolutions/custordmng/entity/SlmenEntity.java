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
@Table(name = "SLMEN")
@Getter
@Setter
@NoArgsConstructor
public class SlmenEntity {

    @Id
    @Column(name = "PERSON", length = 3, nullable = false)
    private String personId;

    @Column(name = "PNAME", length = 34, nullable = false)
    private String fullName = "";
}
