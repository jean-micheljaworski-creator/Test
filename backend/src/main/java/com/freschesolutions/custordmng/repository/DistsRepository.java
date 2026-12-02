package com.freschesolutions.custordmng.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.DistsEntity;

@Repository
public interface DistsRepository extends JpaRepository<DistsEntity, String> {

    @Query("SELECT d FROM DistsEntity d")
    Page<DistsEntity> findAllDistributors(Pageable pageable);

    /**
     * Search distributors by distribution code or description (case-insensitive LIKE).
     * When searchFilter is null or blank, returns all distributors.
     */
    @Query("SELECT d FROM DistsEntity d WHERE (:searchFilter IS NULL OR :searchFilter = '' "
            + "OR UPPER(d.distributionCode) LIKE UPPER(CONCAT('%', :searchFilter, '%')) "
            + "OR UPPER(d.description) LIKE UPPER(CONCAT('%', :searchFilter, '%')))")
    Page<DistsEntity> searchDistributors(@Param("searchFilter") String searchFilter, Pageable pageable);
}
