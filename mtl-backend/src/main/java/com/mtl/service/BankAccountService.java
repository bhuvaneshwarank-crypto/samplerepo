package com.mtl.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mtl.dto.BankAccountResponseDTO;
import com.mtl.dto.CheckResponseDTO;
import com.mtl.dto.EFTResponseDTO;
import com.mtl.entity.MTL_BankAccountInfo;
import com.mtl.repository.BankAccountInfoRepository;
import com.mtl.repository.CustomerRepository;



@Service
public class BankAccountService {

    @Autowired
    private BankAccountInfoRepository bankAccountRepository;

    @Autowired
    private CustomerRepository customerRepository;



    // GET FA FINANCIAL RESPONSE
    public Object getFaFinancial(Long employerId,
                                 String paymentType) {

        List<MTL_BankAccountInfo> accounts =
                bankAccountRepository.getEmployerAccounts(employerId);

        if (accounts.isEmpty()) {
            return null;
        }

        // FETCH CUSTOMER NAME FROM CUSTOMER TABLE
        String payableTo =
                customerRepository
                        .getCustomerName(employerId)
                        .orElse("");

        // CHECK / CHEQUE RESPONSE
        if ("CHECK".equalsIgnoreCase(paymentType)
                || "CHECK".equalsIgnoreCase(paymentType)) {

            CheckResponseDTO response = new CheckResponseDTO();

            response.setPayableTo(payableTo);

            return response;
        }

        // EFT RESPONSE
        if ("EFT".equalsIgnoreCase(paymentType)) {

            EFTResponseDTO response = new EFTResponseDTO();

            response.setPayableTo(payableTo);

            List<BankAccountResponseDTO> bankAccounts =
                    accounts.stream()
                            .map(account -> new BankAccountResponseDTO(
                                    account.getId(),
                                    account.getBankName(),
                                    account.getAccountNumber(),
                                    account.getAccountType(),
                                    account.getBranchName(),
                                    account.getRoutingNumber()
                            ))
                            .toList();

            response.setBankAccounts(bankAccounts);

            return response;
        }

        return null;
    }
}