package com.freschesolutions.custordmng.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freschesolutions.custordmng.entity.CustsEntity;

@Repository
public interface CustsRepository extends JpaRepository<CustsEntity, String> {

    @Query(value = """
        SELECT c FROM CustsEntity c
        WHERE :searchFilter IS NULL OR :searchFilter = ''
           OR c.customerCode = :searchFilter
           OR (c.customerCode <> :searchFilter AND c.customerCode LIKE CONCAT(:searchFilter, '%'))
        ORDER BY
          CASE WHEN c.customerCode = :searchFilter THEN 0 ELSE 1 END ASC,
          c.customerCode ASC
        """, countQuery = """
        SELECT COUNT(c) FROM CustsEntity c
        WHERE :searchFilter IS NULL OR :searchFilter = ''
           OR c.customerCode = :searchFilter
           OR (c.customerCode <> :searchFilter AND c.customerCode LIKE CONCAT(:searchFilter, '%'))
        """)
    Page<CustsEntity> findByCustomerCodeStartingWith(@Param("searchFilter") String searchFilter, Pageable pageable);
}
