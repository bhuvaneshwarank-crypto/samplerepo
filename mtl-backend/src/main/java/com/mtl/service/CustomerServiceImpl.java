package com.mtl.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.mtl.dto.CustomerResponse;
import com.mtl.entity.MTL_Customer;
import com.mtl.entity.MTL_CustomerEmployerMapping;
import com.mtl.exception.ResourceNotFoundException;
import com.mtl.exception.UnauthorizedException;
import com.mtl.exception.ValidationException;
import com.mtl.repository.CustomerEmployerMappingRepository;
import com.mtl.repository.CustomerRepository;

@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerEmployerMappingRepository customerEmployerRepository;
    private final CustomerRepository customerRepository;

    public CustomerServiceImpl(CustomerEmployerMappingRepository customerEmployerRepository,
            CustomerRepository customerRepository) {
        this.customerEmployerRepository = customerEmployerRepository;
        this.customerRepository = customerRepository;
    }

    @Override
    public List<CustomerResponse> getAllCustomers(Long tenantId, Long employerId) {
        try {
            if (tenantId == null) {
                throw new ValidationException("Tenant Id cannot be null");
            }
            if (employerId == null) {
                throw new ValidationException("Employer Id cannot be null");
            }
            List<MTL_CustomerEmployerMapping> customerEmployerMappingList = customerEmployerRepository
                    .getByEmployerIdAndStatusTrue(tenantId, employerId);
            if (customerEmployerMappingList == null || customerEmployerMappingList.isEmpty()) {
                throw new ResourceNotFoundException("No active customer mappings found");
            }
            return customerEmployerMappingList.stream()
                    .map(mapping -> {
                        if (Boolean.FALSE.equals(mapping.getIsActive())) {
                            throw new UnauthorizedException("Employer mapping is inactive");
                        }
                        MTL_Customer customer = customerRepository.findById(mapping.getCustomerId())
                                .orElseThrow(() -> new ResourceNotFoundException("Customer details not found"));
                        CustomerResponse response = new CustomerResponse();
                        response.setCustomerId(customer.getId());
                        response.setCustomerCode(customer.getCustomerCode());
                        response.setCustomerName(customer.getCustomerName());
                        response.setCustomerTypeId(customer.getCustomerTypeId());
                        response.setStatus(customer.getStatus());
                        response.setTenantId(customer.getTenant() != null ? customer.getTenant().getId() : mapping.getTenantId());
                        return response;
                    })
                    .toList();
        } catch (ValidationException | UnauthorizedException | ResourceNotFoundException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new RuntimeException("Failed to fetch customer details");
        }
    }
}
