package com.mtl.dto;

public class FundCalculateDto {

	private Long fundTypeId;
	private String fundName;
	private double fundAmount;

	public Long getFundTypeId() {
		return fundTypeId;
	}

	public void setFundTypeId(Long v) {
		this.fundTypeId = v;
	}

	public String getFundName() {
		return fundName;
	}

	public void setFundName(String v) {
		this.fundName = v;
	}

	public double getFundAmount() {
		return fundAmount;
	}

	public void setFundAmount(double v) {
		this.fundAmount = v;
	}
}