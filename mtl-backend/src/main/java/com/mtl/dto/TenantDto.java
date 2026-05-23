package com.mtl.dto;

import com.mtl.entity.MTL_Address;

import lombok.Data;

@Data
public class TenantDto {

	private String tenantName;

	private MTL_Address address;

	private String tenantCode;

	private String emailId;
	
	private String contactNumber;

}
