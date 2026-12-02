package com.freschesolutions.custordmng.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.Conhdrl1Entity;
import com.freschesolutions.custordmng.entity.Conhdrl1EntityId;

/**
 * Repository for Conhdrl1Entity - LOGICAL FILE ENTITY
 *
 * IMPORTANT: This entity represents a Logical File that points to the physical table 'CONHDR'.
 * Any custom query or native query in this repository that returns multiple rows (List, Set, Page, Stream, ...) MUST include
 * an ORDER BY clause with the following keys: 'ORDER BY XWBCCD ASC, XWORDN ASC'
 *
 * However, queries returning a single scalar value (boolean, Long, Optional, ...)
 * or using aggregate functions (COUNT, SUM, AVG, MAX, MIN, ...) MUST NOT include an ORDER BY clause,
 * as ordering is invalid for single-value results.
 *
 * This ensures data is returned in the correct sequence as defined by the logical file access path.
 */
@Repository
public interface Conhdrl1Repository extends JpaRepository<Conhdrl1Entity, Conhdrl1EntityId> {

    @Query("SELECT e FROM Conhdrl1Entity e WHERE e.debtorCode = :debtorCode "
            + "ORDER BY e.debtorCode ASC, e.contractNumber ASC")
    Page<Conhdrl1Entity> findByDebtorCode(@Param("debtorCode") String debtorCode, Pageable pageable);

    @Query("SELECT e FROM Conhdrl1Entity e WHERE e.debtorCode = :debtorCode "
            + "AND e.contractNumber >= :contractNumberSearch "
            + "ORDER BY e.debtorCode ASC, e.contractNumber ASC")
    Page<Conhdrl1Entity> findByDebtorCodeAndContractNumberFrom(
            @Param("debtorCode") String debtorCode,
            @Param("contractNumberSearch") Integer contractNumberSearch,
            Pageable pageable);
}
