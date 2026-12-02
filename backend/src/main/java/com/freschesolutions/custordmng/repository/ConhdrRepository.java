package com.freschesolutions.custordmng.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.ConhdrEntity;

@Repository
public interface ConhdrRepository extends JpaRepository<ConhdrEntity, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT e FROM ConhdrEntity e WHERE e.contractNumber = :contractNumber")
    Optional<ConhdrEntity> findByContractNumberForUpdate(@Param("contractNumber") Integer contractNumber);

    @Query("SELECT COUNT(e) > 0 FROM ConhdrEntity e WHERE e.contractNumber = :contractNumber")
    boolean existsByContractNumber(@Param("contractNumber") Integer contractNumber);
}
