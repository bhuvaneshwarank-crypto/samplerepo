package com.mtl.dto;

public class RERequestDto {

    private Long agreementId;
    private Long jobClassId;
    private Double annuity;
    private Double stHours;
    private Double otHours;
    private Double dtHours;
    private boolean annuityEdited;

    public Long getAgreementId() {
        return agreementId;
    }

    public void setAgreementId(Long agreementId) {
        this.agreementId = agreementId;
    }

    public Long getJobClassId() {
        return jobClassId;
    }

    public void setJobClassId(Long jobClassId) {
        this.jobClassId = jobClassId;
    }

    public Double getStHours() {
        return stHours;
    }

    public void setStHours(Double stHours) {
        this.stHours = stHours;
    }

    public Double getOtHours() {
        return otHours;
    }

    public void setOtHours(Double otHours) {
        this.otHours = otHours;
    }

    public Double getDtHours() {
        return dtHours;
    }

    public void setDtHours(Double dtHours) {
        this.dtHours = dtHours;
    }

    public boolean isAnnuityEdited() {
        return annuityEdited;
    }

    public void setAnnuityEdited(boolean annuityEdited) {
        this.annuityEdited = annuityEdited;
    }

    public Double getAnnuity() {
        return annuity;
    }

    public void setAnnuity(Double annuity) {
        this.annuity = annuity;
    }
}