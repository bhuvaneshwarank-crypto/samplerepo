package com.mtl.dto;

import java.util.List;

public class FAReportRequestDTO {

	// Screen 1 - FAHeader
	private FAHeaderDTO faHeader;

	// Screen 2 - FAR grid rows + totals
	private FARSummaryDTO fars;
	
	private String status;

	// Fund calculation list — one entry per FAR row, matched by memberId
	// annuityEdited = true -> saved to FDByEmployer
	// annuityEdited = false -> saved to FDByRulesEngine
	private List<REResponseDto> farFundCalculationList;

	// Screen 3 - FAFinancial
	private FAFinancialDTO faFinancial;

	public FAHeaderDTO getFaHeader() {
		return faHeader;
	}

	public void setFaHeader(FAHeaderDTO v) {
		this.faHeader = v;
	}

	public FARSummaryDTO getFars() {
		return fars;
	}

	public void setFars(FARSummaryDTO v) {
		this.fars = v;
	}
	
	public String getStatus() {
	    return status;
	}

	public void setStatus(String status) {
	    this.status = status;
	}

	public List<REResponseDto> getFarFundCalculationList() {
		return farFundCalculationList;
	}

	public void setFarFundCalculationList(List<REResponseDto> v) {
		this.farFundCalculationList = v;
	}

	public FAFinancialDTO getFaFinancial() {
		return faFinancial;
	}

	public void setFaFinancial(FAFinancialDTO v) {
		this.faFinancial = v;
	}
}