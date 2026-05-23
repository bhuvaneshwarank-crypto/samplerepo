package com.mtl.dto;

import java.util.List;

public class EFTResponseDTO {

    private String payableTo;

    private List<BankAccountResponseDTO> bankAccounts;

    public String getPayableTo() {
        return payableTo;
    }

    public void setPayableTo(String payableTo) {
        this.payableTo = payableTo;
    }

    public List<BankAccountResponseDTO> getBankAccounts() {
        return bankAccounts;
    }

    public void setBankAccounts(List<BankAccountResponseDTO> bankAccounts) {
        this.bankAccounts = bankAccounts;
    }
}