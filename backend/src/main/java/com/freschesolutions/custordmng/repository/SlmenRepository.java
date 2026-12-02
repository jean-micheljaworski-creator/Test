package com.freschesolutions.custordmng.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.SlmenEntity;

@Repository
public interface SlmenRepository extends JpaRepository<SlmenEntity, String> {

    @Query("SELECT s FROM SlmenEntity s")
    Page<SlmenEntity> findAllSalespersons(Pageable pageable);

    /**
     * Search salespersons by person code or full name (case-insensitive LIKE).
     * When searchFilter is null or blank, returns all salespersons.
     */
    @Query("SELECT s FROM SlmenEntity s WHERE (:searchFilter IS NULL OR :searchFilter = '' "
            + "OR UPPER(s.personId) LIKE UPPER(CONCAT('%', :searchFilter, '%')) "
            + "OR UPPER(s.fullName) LIKE UPPER(CONCAT('%', :searchFilter, '%')))")
    Page<SlmenEntity> searchSalespersons(@Param("searchFilter") String searchFilter, Pageable pageable);
}
