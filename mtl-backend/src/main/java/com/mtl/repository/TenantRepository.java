package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_Tenant;

@Repository
public interface TenantRepository extends JpaRepository<MTL_Tenant, Long> {

    boolean existsByTenantCode(String tenantCode);

    boolean existsByPrimaryEmail(String emailId);

    boolean existsByPrimaryContactNumber(String contactNumber);

    Optional<MTL_Tenant> findByTenantCode(String tenantCode);

    Optional<MTL_Tenant> findByPrimaryEmail(String emailId);

    Optional<MTL_Tenant> findByPrimaryContactNumber(String contactNumber);
}
