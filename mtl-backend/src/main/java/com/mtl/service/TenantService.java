package com.mtl.service;

import java.util.List;

import com.mtl.dto.TenantDto;
import com.mtl.entity.MTL_Tenant;

public interface TenantService {

	MTL_Tenant createTenant(TenantDto tenantDto);

	MTL_Tenant getTenantById(Long id);

    List<MTL_Tenant> getAllTenants();
}
