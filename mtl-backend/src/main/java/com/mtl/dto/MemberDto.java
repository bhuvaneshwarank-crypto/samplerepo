package com.mtl.dto;



import com.mtl.entity.MTL_Tenant;

import lombok.Data;

@Data
public class MemberDto {
	
	private MTL_Tenant tenant;

    private AddressDto address;

    private String ssn;

    private String firstName;

    private String lastName;

    private String initial;

    private String email;

    private String contactNumber;
    
}
