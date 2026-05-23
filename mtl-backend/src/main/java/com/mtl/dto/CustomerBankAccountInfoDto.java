package com.mtl.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerBankAccountInfoDto {

    private Long accountInfoId;
    private Long customerId;
    private String bankName;
    private String accountNumber;
    private String accountType;
    private String branchName;
    private String routingNumber;
    private boolean primaryAccount;
    private boolean active;
}
