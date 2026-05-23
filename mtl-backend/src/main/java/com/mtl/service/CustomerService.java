package com.mtl.service;

import com.mtl.dto.CustomerResponse;

import java.util.List;

public interface CustomerService {

	List<CustomerResponse> getAllCustomers(Long tenantId, Long employerId);

}
