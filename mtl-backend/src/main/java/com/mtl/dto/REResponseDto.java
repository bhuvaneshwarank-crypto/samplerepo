package com.mtl.dto;

import java.util.List;

public class REResponseDto {

    private Long memberId;
    private Long jobClassId;
	private double totalFund;
	private double standardTimeHours;
    private double overTimeHours;
    private double doubleTimeHours;
    private boolean annuityEdited;
    private List<FundCalculateDto> fundCalculatedList;
    private double grossWages;

    public double getGrossWages() {
        return grossWages;
    }

    public void setGrossWages(double grossWages) {
        this.grossWages = grossWages;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long v) {
        this.memberId = v;
    }

    public double getTotalFund() {
        return totalFund;
    }

    public void setTotalFund(double v) {
        this.totalFund = v;
    }

    public double getStandardTimeHours() {
        return standardTimeHours;
    }

    public void setStandardTimeHours(double v) {
        this.standardTimeHours = v;
    }

    public double getOverTimeHours() {
        return overTimeHours;
    }

    public void setOverTimeHours(double v) {
        this.overTimeHours = v;
    }

    public double getDoubleTimeHours() {
        return doubleTimeHours;
    }

    public void setDoubleTimeHours(double v) {
        this.doubleTimeHours = v;
    }

    public boolean isAnnuityEdited() {
        return annuityEdited;
    }
    
    public Long getJobClassId() {
		return jobClassId;
	}

	public void setJobClassId(Long jobClassId) {
		this.jobClassId = jobClassId;
	}

    public void setAnnuityEdited(boolean v) {
        this.annuityEdited = v;
    }

    public List<FundCalculateDto> getFundCalculatedList() {
        return fundCalculatedList;
    }

    public void setFundCalculatedList(List<FundCalculateDto> v) {
        this.fundCalculatedList = v;
    }

}