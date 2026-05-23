package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_BankAccountInfo;
import com.mtl.enumeration.EntityType;

@Repository
public interface BankAccountInfoRepository extends JpaRepository<MTL_BankAccountInfo, Long> {

    @Query("""
        SELECT b
        FROM MTL_BankAccountInfo b
        WHERE b.entityId = :employerId
        AND b.entityType = com.mtl.enumeration.EntityType.EMPLOYER
        AND b.active = true
    """)
    List<MTL_BankAccountInfo> getEmployerAccounts(@Param("employerId") Long employerId);

    @Query("""
        SELECT b
        FROM MTL_BankAccountInfo b
        WHERE b.entityId = :employerId
        AND b.entityType = com.mtl.enumeration.EntityType.EMPLOYER
        AND b.active = true
    """)
    List<MTL_BankAccountInfo> getEmployerBankInfo(@Param("employerId") Long employerId);

    List<MTL_BankAccountInfo> findByEntityIdAndEntityType(Long entityId, EntityType entityType);
}
