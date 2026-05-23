package com.mtl.dto;

import java.math.BigDecimal;
import java.util.List;

public class HourTypeRow {
	private String rowType; // "ST" | "OT" | "DT"
	private BigDecimal hours; // mtlStandardTime / otHours / dtHours
	private List<FundValue> fundValues; // same order as FUND_CODE_LIST
	private BigDecimal rowTotal; // sum of FundValue.amount

	public HourTypeRow() {
	}

	public HourTypeRow(String rowType, BigDecimal hours, List<FundValue> fundValues, BigDecimal rowTotal) {
		this.rowType = rowType;
		this.hours = hours;
		this.fundValues = fundValues;
		this.rowTotal = rowTotal;
	}

	public String getRowType() {
		return rowType;
	}

	public BigDecimal getHours() {
		return hours;
	}

	public List<FundValue> getFundValues() {
		return fundValues;
	}

	public BigDecimal getRowTotal() {
		return rowTotal;
	}

	public void setRowType(String v) {
		rowType = v;
	}

	public void setHours(BigDecimal v) {
		hours = v;
	}

	public void setFundValues(List<FundValue> v) {
		fundValues = v;
	}

	public void setRowTotal(BigDecimal v) {
		rowTotal = v;
	}
}