package com.freschesolutions.custordmng.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.Cusfl3Entity;

/**
 * Repository for Cusfl3Entity - LOGICAL FILE ENTITY
 *
 * IMPORTANT: This entity represents a Logical File that points to the physical table 'CUSF'.
 * Any custom query or native query in this repository that returns multiple rows (List, Set, Page, Stream, ...) MUST include
 * an ORDER BY clause with the following keys: 'ORDER BY CUSNO ASC'
 *
 * However, queries returning a single scalar value (boolean, Long, Optional, ...)
 * or using aggregate functions (COUNT, SUM, AVG, MAX, MIN, ...) MUST NOT include an ORDER BY clause,
 * as ordering is invalid for single-value results.
 *
 * This ensures data is returned in the correct sequence as defined by the logical file access path.
 */
@Repository
public interface Cusfl3Repository extends JpaRepository<Cusfl3Entity, Integer> {

    /**
     * Search prospect/customer records by company name or customer number (case-insensitive LIKE).
     * When searchFilter is null or blank, returns all prospect/customer records.
     * ORDER BY CUSNO ASC is applied through the Pageable sort, matching the logical file key.
     */
    @Query("SELECT c FROM Cusfl3Entity c WHERE (:searchFilter IS NULL OR :searchFilter = '' "
            + "OR UPPER(c.companyName) LIKE UPPER(CONCAT('%', :searchFilter, '%')) "
            + "OR CAST(c.customerNumber AS string) LIKE CONCAT('%', :searchFilter, '%'))")
    Page<Cusfl3Entity> searchProspectCustomers(@Param("searchFilter") String searchFilter, Pageable pageable);
}
