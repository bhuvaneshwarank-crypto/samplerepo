package com.mtl.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class WageReportWrapper {

	private String     employerName;
    private String     customerName;
    private LocalDate  workPeriodStart;   // MTL_FAHeader.workPeriodStartDate
    private LocalDate  workPeriodEnd;     // MTL_FAHeader.workPeriodEndDate
    private String     periodType;        // MTL_FAHeader.periodType
    private String     headerStatus;      // MTL_FAHeader.status
    private BigDecimal paymentAmount;     // FAFinancial.amount
    private String     transactionRef;    // FAFinancial.transactionRefNo
    private String     paymentStatus;     // FAFinancial.status
 
    // ── Data rows ──
    private List<MemberGroup> memberGroups;
}
