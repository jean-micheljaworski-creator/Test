package com.freschesolutions.custordmng.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.CusfEntity;

@Repository
public interface CusfRepository extends JpaRepository<CusfEntity, Integer> {}
