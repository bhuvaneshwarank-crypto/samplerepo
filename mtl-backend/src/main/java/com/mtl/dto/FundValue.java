package com.mtl.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class FundValue {
	private String fundCode; // "HW", "IEF", "WA" …
	private BigDecimal rate; // MTL_Fund.fundRate cast to BigDecimal
	private BigDecimal amount; // hours × rate (2dp)

	public FundValue() {
	}

	public FundValue(String fundCode, BigDecimal rate, BigDecimal amount) {
		this.fundCode = fundCode;
		this.rate = rate;
		this.amount = amount;
	}

	public String getFundCode() {
		return fundCode;
	}

	public BigDecimal getRate() {
		return rate;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setFundCode(String v) {
		fundCode = v;
	}

	public void setRate(BigDecimal v) {
		rate = v;
	}

	public void setAmount(BigDecimal v) {
		amount = v;
	}
}