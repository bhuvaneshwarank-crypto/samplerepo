package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAHeader;

@Repository
public interface FAHeaderRepository extends JpaRepository<MTL_FAHeader, Long> {

    List<MTL_FAHeader> findByRecordStatus(String status);

    List<MTL_FAHeader> findByTenantId(Long tenantId);

    List<MTL_FAHeader> findByTenantIdAndRecordStatus(Long tenantId, String status);

    List<MTL_FAHeader> findByEmployerId(Long employerId);
}
