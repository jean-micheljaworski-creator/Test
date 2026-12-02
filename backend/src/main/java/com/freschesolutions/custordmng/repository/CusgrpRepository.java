package com.freschesolutions.custordmng.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.CusgrpEntity;

@Repository
public interface CusgrpRepository extends JpaRepository<CusgrpEntity, String> {

    @Query("SELECT e FROM CusgrpEntity e")
    Page<CusgrpEntity> findAllCustomerGroups(Pageable pageable);

    /**
     * Search customer groups by code or description (case-insensitive LIKE).
     * When searchFilter is null or blank, returns all groups.
     */
    @Query("SELECT g FROM CusgrpEntity g WHERE (:searchFilter IS NULL OR :searchFilter = '' "
            + "OR UPPER(g.customerGroupCode) LIKE UPPER(CONCAT('%', :searchFilter, '%')) "
            + "OR UPPER(g.description) LIKE UPPER(CONCAT('%', :searchFilter, '%')))")
    Page<CusgrpEntity> searchCustomerGroups(@Param("searchFilter") String searchFilter, Pageable pageable);
}
