package com.freschesolutions.custordmng.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.TrnhstEntity;
import com.freschesolutions.custordmng.entity.TrnhstEntityId;

@Repository
public interface TrnhstRepository extends JpaRepository<TrnhstEntity, TrnhstEntityId> {
    // Empty - no methods initially
}
