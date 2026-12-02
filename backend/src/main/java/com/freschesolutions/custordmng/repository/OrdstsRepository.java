package com.freschesolutions.custordmng.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.OrdstsEntity;

@Repository
public interface OrdstsRepository extends JpaRepository<OrdstsEntity, String> {
    // Empty - no methods initially
}
