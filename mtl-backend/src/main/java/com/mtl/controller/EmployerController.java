package com.mtl.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mtl.dto.AgreementDetailsResponse;
import com.mtl.dto.ApiResponse;
import com.mtl.dto.CustomerResponse;
import com.mtl.service.AgreementService;
import com.mtl.service.CustomerService;

@RestController
@RequestMapping("/api/v1/employer-portal")
@CrossOrigin("*")
public class EmployerController {

    private final CustomerService customerService;
    private final AgreementService agreementService;

    public EmployerController(CustomerService customerService, AgreementService agreementService) {
        this.customerService = customerService;
        this.agreementService = agreementService;
    }


    @GetMapping("/customers")
    public ResponseEntity<ApiResponse<List<CustomerResponse>>>getAllCustomers(@RequestParam Long tenantId, @RequestParam Long employerId) {
       List<CustomerResponse>customerResponse =customerService.getAllCustomers(tenantId,employerId);
        ApiResponse<List<CustomerResponse>> response = new ApiResponse<>(200, "Customers mapped with this Employer is fetched successfully", customerResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/agreementDetails")
    public ResponseEntity<ApiResponse<AgreementDetailsResponse>> getAgreementDetails(@RequestParam Long employerId, @RequestParam Long customerId) {
        AgreementDetailsResponse agreementDetailsResponse = agreementService.getAgreementDetails(employerId, customerId);
        ApiResponse<AgreementDetailsResponse> response = new ApiResponse<>(200, "Agreements mapped with Customer and Employer fetched successfully", agreementDetailsResponse);
        return ResponseEntity.ok(response);
    }

}

