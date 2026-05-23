package com.mtl.dto;



import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CustomerResponse {
	
	private Long customerId;
	private Long tenantId;
	private String customerName;
	private String customerCode;
	private Long customerTypeId;
	private Boolean status;
}
