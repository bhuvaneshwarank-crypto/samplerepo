package com.mtl.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mtl.dto.TenantDto;
import com.mtl.entity.MTL_Tenant;
import com.mtl.repository.TenantRepository;
import com.mtl.service.TenantService;

@Service
public class TenantServiceImpl implements TenantService {

	@Autowired
	private TenantRepository tenantRepository;

	@Override
	public MTL_Tenant createTenant(TenantDto tenantDto) {

		MTL_Tenant tenant = new MTL_Tenant();

		if (tenantRepository.existsByTenantCode(tenantDto.getTenantCode())) {
			throw new RuntimeException("Tenant code already exists");
		}

		if (tenantRepository.existsByPrimaryEmail(tenantDto.getEmailId())) {
			throw new RuntimeException("Email already exists");
		}

		if (tenantRepository.existsByPrimaryContactNumber(tenantDto.getContactNumber())) {
			throw new RuntimeException("Phone number already exists");
		}

		tenant.setPrimaryEmail(tenantDto.getEmailId());
		tenant.setPrimaryContactNumber(tenantDto.getContactNumber());
		tenant.setTenantCode(tenantDto.getTenantCode());
		tenant.setTenantName(tenantDto.getTenantName());
		tenant.setActive(true);

		return tenantRepository.save(tenant);
	}

	@Override
	public MTL_Tenant getTenantById(Long id) {
		return tenantRepository.findById(id).orElseThrow(() -> new RuntimeException("Tenant not found with id: " + id));
	}

	@Override
	public List<MTL_Tenant> getAllTenants() {
		return tenantRepository.findAll();
	}
}
