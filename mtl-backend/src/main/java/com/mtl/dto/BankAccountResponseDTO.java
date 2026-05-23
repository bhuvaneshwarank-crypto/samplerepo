package com.mtl.dto;

public class BankAccountResponseDTO {

    private Long bankAccountInfoId;

    private String bankName;

    private String accountNumber;

    private String accountType;

    private String branchName;

    private String routingNumber;

    public BankAccountResponseDTO() {
    }

    public BankAccountResponseDTO(
            Long bankAccountInfoId,
            String bankName,
            String accountNumber,
            String accountType,
            String branchName,
            String routingNumber) {

        this.bankAccountInfoId = bankAccountInfoId;
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.branchName = branchName;
        this.routingNumber = routingNumber;
    }

    public Long getBankAccountInfoId() {
        return bankAccountInfoId;
    }

    public void setBankAccountInfoId(Long bankAccountInfoId) {
        this.bankAccountInfoId = bankAccountInfoId;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getBranchName() {
        return branchName;
    }

    public void setBranchName(String branchName) {
        this.branchName = branchName;
    }

    public String getRoutingNumber() {
        return routingNumber;
    }

    public void setRoutingNumber(String routingNumber) {
        this.routingNumber = routingNumber;
    }
}