package com.mtl.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Wraps all FAR grid data: - farList -> each element = one row in the grid =
 * one FARecord in DB - totalFunds -> bottom total row of the grid (Annuity,
 * H&W, Pension totals) - total hours -> total ST, OT, DT hours shown at the
 * bottom of grid - total wages -> total gross wages shown at the bottom of grid
 */
public class FARSummaryDTO {

	// Each element = one row in the grid = one FARecord saved in DB
	private List<FARecordDTO> farList;

	// Bottom total row - total ST hours across all grid rows
	private BigDecimal totalStHours;

	// Bottom total row - total OT hours across all grid rows
	private BigDecimal totalOtHours;

	// Bottom total row - total DT hours across all grid rows
	private BigDecimal totalDtHours;

	// Bottom total row - total gross wages across all grid rows
	private BigDecimal totalGrossWagesAmount;

	// Bottom total row - total fund amounts calculated by rules engine
	// (Annuity, H&W, Pension etc. totals)
	private List<FundDetailDTO> totalFundsByRuleEngine;

	// Bottom total row - total fund amounts entered by employer
	// (Annuity, H&W, Pension etc. totals)
	private List<FundDetailDTO> totalFundsByEmployer;

	public List<FARecordDTO> getFarList() {
		return farList;
	}

	public void setFarList(List<FARecordDTO> v) {
		this.farList = v;
	}

	public BigDecimal getTotalStHours() {
		return totalStHours;
	}

	public void setTotalStHours(BigDecimal v) {
		this.totalStHours = v;
	}

	public BigDecimal getTotalOtHours() {
		return totalOtHours;
	}

	public void setTotalOtHours(BigDecimal v) {
		this.totalOtHours = v;
	}

	public BigDecimal getTotalDtHours() {
		return totalDtHours;
	}

	public void setTotalDtHours(BigDecimal v) {
		this.totalDtHours = v;
	}

	public BigDecimal getTotalGrossWagesAmount() {
		return totalGrossWagesAmount;
	}

	public void setTotalGrossWagesAmount(BigDecimal v) {
		this.totalGrossWagesAmount = v;
	}

	public List<FundDetailDTO> getTotalFundsByRuleEngine() {
		return totalFundsByRuleEngine;
	}

	public void setTotalFundsByRuleEngine(List<FundDetailDTO> v) {
		this.totalFundsByRuleEngine = v;
	}

	public List<FundDetailDTO> getTotalFundsByEmployer() {
		return totalFundsByEmployer;
	}

	public void setTotalFundsByEmployer(List<FundDetailDTO> v) {
		this.totalFundsByEmployer = v;
	}
}