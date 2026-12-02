package com.freschesolutions.custordmng.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.Trnhstl3Entity;
import com.freschesolutions.custordmng.entity.Trnhstl3EntityId;

/**
 * Repository for Trnhstl3Entity - LOGICAL FILE ENTITY
 *
 * IMPORTANT: This entity represents a Logical File that points to the physical table 'TRNHST'.
 * Any custom query or native query in this repository that returns multiple rows (List, Set, Page, Stream, ...) MUST include
 * an ORDER BY clause with the following keys: 'ORDER BY XWBCCD ASC, XWE4NB ASC, XWRICD ASC'
 *
 * However, queries returning a single scalar value (boolean, Long, Optional, ...)
 * or using aggregate functions (COUNT, SUM, AVG, MAX, MIN, ...) MUST NOT include an ORDER BY clause,
 * as ordering is invalid for single-value results.
 *
 * This ensures data is returned in the correct sequence as defined by the logical file access path.
 */
@Repository
public interface Trnhstl3Repository extends JpaRepository<Trnhstl3Entity, Trnhstl3EntityId> {
    // Empty - no methods initially
}
