package com.mtl.dto;

import java.time.LocalDate;

public class FAHeaderDTO {

    private Long mtlFAHeaderId;           // null on create, populated on update/draft
    private Long mtlTenantId;
    private Long mtlCustomerId;
    private Long mtlEmployerId;
    private Long mtlAgreementId;
    private Long mtlFAHeaderStatusId;
    private Long mtlFAHeaderProcessStatusId;
    private Long mtlReportingFrequencyId;
    private Long mtlReportTypesId;
    private LocalDate mtlWorkPeriodStartDate;
    private LocalDate mtlWorkPeriodEndDate;
    private Long mtlCreatedBy;
    private Long mtlUpdatedBy;

    public Long getMtlFAHeaderId() { return mtlFAHeaderId; }
    public void setMtlFAHeaderId(Long v) { this.mtlFAHeaderId = v; }

    public Long getMtlTenantId() { return mtlTenantId; }
    public void setMtlTenantId(Long v) { this.mtlTenantId = v; }

    public Long getMtlCustomerId() { return mtlCustomerId; }
    public void setMtlCustomerId(Long v) { this.mtlCustomerId = v; }

    public Long getMtlEmployerId() { return mtlEmployerId; }
    public void setMtlEmployerId(Long v) { this.mtlEmployerId = v; }

    public Long getMtlAgreementId() { return mtlAgreementId; }
    public void setMtlAgreementId(Long v) { this.mtlAgreementId = v; }

    public Long getMtlFAHeaderStatusId() { return mtlFAHeaderStatusId; }
    public void setMtlFAHeaderStatusId(Long v) { this.mtlFAHeaderStatusId = v; }

    public Long getMtlFAHeaderProcessStatusId() { return mtlFAHeaderProcessStatusId; }
    public void setMtlFAHeaderProcessStatusId(Long v) { this.mtlFAHeaderProcessStatusId = v; }

    public Long getMtlReportingFrequencyId() { return mtlReportingFrequencyId; }
    public void setMtlReportingFrequencyId(Long v) { this.mtlReportingFrequencyId = v; }

    public Long getMtlReportTypesId() { return mtlReportTypesId; }
    public void setMtlReportTypesId(Long v) { this.mtlReportTypesId = v; }

    public LocalDate getMtlWorkPeriodStartDate() { return mtlWorkPeriodStartDate; }
    public void setMtlWorkPeriodStartDate(LocalDate v) { this.mtlWorkPeriodStartDate = v; }

    public LocalDate getMtlWorkPeriodEndDate() { return mtlWorkPeriodEndDate; }
    public void setMtlWorkPeriodEndDate(LocalDate v) { this.mtlWorkPeriodEndDate = v; }

    public Long getMtlCreatedBy() { return mtlCreatedBy; }
    public void setMtlCreatedBy(Long v) { this.mtlCreatedBy = v; }

    public Long getMtlUpdatedBy() { return mtlUpdatedBy; }
    public void setMtlUpdatedBy(Long v) { this.mtlUpdatedBy = v; }
}
