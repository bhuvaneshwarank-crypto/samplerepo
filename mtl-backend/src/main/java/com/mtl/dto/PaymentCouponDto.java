package com.mtl.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCouponDto {

	private String employerId;
	private String address;
	private String cityStateZip;
	private String phone;
	private String federalID;
	
	//customer details
	private String customerName;
	private String employerName;

	private String reportPeriod;
	private String ediReference;
	private String agreementName;
	private String agreementCode;
	private String reportType;
	private String jobClassType;
	private String dateFinalized;
	private String employerNotes;

	private String paymentAmount;
	private String creditAmount;
	private String balanceAmount;
	private String paymentType;
	private String paymentDate;
	private String payableTo;
	private String mailTo;
}