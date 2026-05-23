package com.mtl.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;

@Data
public class FAFinancialDTO {

	private Long mtlFAFinanceId;
	private Long mtlTenantId;

	// Common fields for both EFT and Check
	private Long mtlPaymentTypeId; // 1 = EFT, 2 = Check (from MTL_PaymentType table)
	private String mtlPaymentTypeCode; // "EFT" or "CHECK"
	private LocalDate mtlPaymentDate;
	private BigDecimal mtlAmount;
	private String mtlPayableTo; // Address ID - "Iron workers - 229"
	private String mtlInstructions; // Instructions text box

	private Long mtlFAFinancialProcessStatusId;
	private Long mtlFAFinancialStatusId;
	private String mtlTransactionRefNo;

	// EFT specific fields
	private Long mtlBankAccountInfoId; // Bank account dropdown value

	// Check specific fields
	private String mtlCheckReferenceNo; // Check Reference No input
	private String mtlMailTo; // Mail to address text

	private Long mtlCreatedBy;
	private Long mtlUpdatedBy;
	
	private String mtlEmployeeNotes;
    private String mtldateFinalised;
}