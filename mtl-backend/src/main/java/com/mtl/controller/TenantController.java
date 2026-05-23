package com.mtl.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mtl.dto.TenantDto;
import com.mtl.entity.MTL_Tenant;
import com.mtl.service.TenantService;
import com.mtl.utils.APIResponse;
import com.mtl.utils.Response;


@RestController
@RequestMapping("/api/v1")
public class TenantController {

	@Autowired
	private TenantService tenantService;
	
	@PostMapping("/add-tenant")
	public APIResponse<?> createTenant(@RequestBody TenantDto tenantDto) {
		try {
			MTL_Tenant tenant = tenantService.createTenant(tenantDto);
			return Response.getSuccessResponse(tenant, "MEMBER CREATED SUCCESSFULLY", HttpStatus.OK);
		} catch (Exception e) {
			return Response.getFailureResponse(e, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
