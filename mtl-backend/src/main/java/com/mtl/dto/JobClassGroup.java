package com.mtl.dto;

import java.math.BigDecimal;
import java.util.List;

public class JobClassGroup {
	private Long memberId;
	private String jobClassCode;
	private List<HourTypeRow> hourRows; // [ST, OT, DT]
	private List<BigDecimal> fundSubtotals; // column sums — one per fund
	private BigDecimal groupTotal; // sum of all 3 rowTotals

	public JobClassGroup() {
	}

	public Long getMemberId() {
		return memberId;
	}

	public String getJobClassCode() {
		return jobClassCode;
	}

	public List<HourTypeRow> getHourRows() {
		return hourRows;
	}

	public List<BigDecimal> getFundSubtotals() {
		return fundSubtotals;
	}

	public BigDecimal getGroupTotal() {
		return groupTotal;
	}

	public void setMemberId(Long v) {
		memberId = v;
	}

	public void setJobClassCode(String v) {
		jobClassCode = v;
	}

	public void setHourRows(List<HourTypeRow> v) {
		hourRows = v;
	}

	public void setFundSubtotals(List<BigDecimal> v) {
		fundSubtotals = v;
	}

	public void setGroupTotal(BigDecimal v) {
		groupTotal = v;
	}
}