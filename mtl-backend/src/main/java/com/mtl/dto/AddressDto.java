package com.mtl.dto;

import lombok.Data;

@Data
public class AddressDto {
	
	private Long id;

    private String address;

    private String city;

    private String stateCode;

    private String country;

    private String zipCode;
    
}