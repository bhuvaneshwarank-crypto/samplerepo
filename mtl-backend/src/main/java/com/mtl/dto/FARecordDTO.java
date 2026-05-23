package com.mtl.dto;

import java.math.BigDecimal;
import java.util.List;

public class FARecordDTO {

	private Long mtlFARId;
	private Long mtlTenantId;
	private Long mtlMemberId;
	private Long mtlFundTypeJobClassId;
	private BigDecimal mtlStandardTime;
	private BigDecimal mtlOverTime;
	private BigDecimal mtlDoubleTime;
	private BigDecimal mtlGrossWages;
	private Long mtlCreatedBy;
	private Long mtlUpdatedBy;

	// New fields matching UI and TypeScript interface
	private Long ssn;
	private Long memberId;
	private Long jobClassId;
	private BigDecimal stHours;
	private BigDecimal otHours;
	private BigDecimal dtHours;
	private BigDecimal grossWages;

	// Fund amounts entered by employer per row (Annuity, H&W, Pension etc.)
	private List<FundDetailDTO> fdByEmployer;

	// Fund amounts calculated by rules engine per row
	private List<FundDetailDTO> fdByRuleEngine;

	// Existing getters and setters
	public Long getMtlFARId() {
		return mtlFARId;
	}

	public void setMtlFARId(Long v) {
		this.mtlFARId = v;
	}

	public Long getMtlTenantId() {
		return mtlTenantId;
	}

	public void setMtlTenantId(Long v) {
		this.mtlTenantId = v;
	}

	public Long getMtlMemberId() {
		return mtlMemberId;
	}

	public void setMtlMemberId(Long v) {
		this.mtlMemberId = v;
	}

	public Long getMtlFundTypeJobClassId() {
		return mtlFundTypeJobClassId;
	}

	public void setMtlFundTypeJobClassId(Long v) {
		this.mtlFundTypeJobClassId = v;
	}

	public BigDecimal getMtlStandardTime() {
		return mtlStandardTime;
	}

	public void setMtlStandardTime(BigDecimal v) {
		this.mtlStandardTime = v;
	}

	public BigDecimal getMtlOverTime() {
		return mtlOverTime;
	}

	public void setMtlOverTime(BigDecimal v) {
		this.mtlOverTime = v;
	}

	public BigDecimal getMtlDoubleTime() {
		return mtlDoubleTime;
	}

	public void setMtlDoubleTime(BigDecimal v) {
		this.mtlDoubleTime = v;
	}

	public BigDecimal getMtlGrossWages() {
		return mtlGrossWages;
	}

	public void setMtlGrossWages(BigDecimal v) {
		this.mtlGrossWages = v;
	}

	public Long getMtlCreatedBy() {
		return mtlCreatedBy;
	}

	public void setMtlCreatedBy(Long v) {
		this.mtlCreatedBy = v;
	}

	public Long getMtlUpdatedBy() {
		return mtlUpdatedBy;
	}

	public void setMtlUpdatedBy(Long v) {
		this.mtlUpdatedBy = v;
	}

	// New getters and setters
	public Long getSsn() {
		return ssn;
	}

	public void setSsn(Long v) {
		this.ssn = v;
	}

	public Long getMemberId() {
		return memberId;
	}

	public void setMemberId(Long v) {
		this.memberId = v;
	}

	public Long getJobClassId() {
		return jobClassId;
	}

	public void setJobClassId(Long v) {
		this.jobClassId = v;
	}

	public BigDecimal getStHours() {
		return stHours;
	}

	public void setStHours(BigDecimal v) {
		this.stHours = v;
	}

	public BigDecimal getOtHours() {
		return otHours;
	}

	public void setOtHours(BigDecimal v) {
		this.otHours = v;
	}

	public BigDecimal getDtHours() {
		return dtHours;
	}

	public void setDtHours(BigDecimal v) {
		this.dtHours = v;
	}

	public BigDecimal getGrossWages() {
		return grossWages;
	}

	public void setGrossWages(BigDecimal v) {
		this.grossWages = v;
	}

	public List<FundDetailDTO> getFdByEmployer() {
		return fdByEmployer;
	}

	public void setFdByEmployer(List<FundDetailDTO> v) {
		this.fdByEmployer = v;
	}

	public List<FundDetailDTO> getFdByRuleEngine() {
		return fdByRuleEngine;
	}

	public void setFdByRuleEngine(List<FundDetailDTO> v) {
		this.fdByRuleEngine = v;
	}
}