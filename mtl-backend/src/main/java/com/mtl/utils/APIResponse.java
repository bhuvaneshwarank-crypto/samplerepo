package com.mtl.utils;

import org.springframework.http.HttpStatus;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class APIResponse<T> {
	
	private HttpStatus httpStatus;

    private String message;

    private T data;
}
