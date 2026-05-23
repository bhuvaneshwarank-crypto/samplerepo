package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_CustomerEmployerMapping;

@Repository
public interface CustomerEmployerMappingRepository extends JpaRepository<MTL_CustomerEmployerMapping, Long> {

    @Query("""
        SELECT mapping
        FROM MTL_CustomerEmployerMapping mapping
        WHERE mapping.tenantId = :tenantId
        AND mapping.employerId = :employerId
        AND mapping.isActive = true
        """)
    List<MTL_CustomerEmployerMapping> getByEmployerIdAndStatusTrue(
            @Param("tenantId") Long tenantId,
            @Param("employerId") Long employerId);

}
