package com.mtl.dto;

import java.math.BigDecimal;

/**
 * Represents one fund type and its amount. Used for Annuity, H&W, Pension etc.
 * per row and in totals.
 */
public class FundDetailDTO {

	private Long fundTypeId;
	private String fundTypeCode;
	private String fundName;
	private BigDecimal fundAmount;

	public Long getFundTypeId() {
		return fundTypeId;
	}

	public void setFundTypeId(Long v) {
		this.fundTypeId = v;
	}

	public String getFundTypeCode() {
		return fundTypeCode;
	}

	public void setFundTypeCode(String v) {
		this.fundTypeCode = v;
	}

	public String getFundName() {
		return fundName;
	}

	public void setFundName(String v) {
		this.fundName = v;
	}

	public BigDecimal getFundAmount() {
		return fundAmount;
	}

	public void setFundAmount(BigDecimal v) {
		this.fundAmount = v;
	}
}