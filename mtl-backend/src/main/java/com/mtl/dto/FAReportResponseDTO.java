package com.mtl.dto;

import java.util.List;

public class FAReportResponseDTO {

    // =========================================================
    // COMMON RESPONSE
    // =========================================================

    private String message;

    private String status;

    // =========================================================
    // MAIN TABLE IDS
    // =========================================================

    private Long faHeaderId;

    private Long faFinancialId;

    // =========================================================
    // EXTRA TABLE IDS
    // =========================================================

    private List<Long> fdByEmployerIds;

    private List<Long> fdByRulesEngineIds;

    private Long faSummaryId;

    private List<Long> faFundInfoIds;

    // =========================================================
    // DEFAULT CONSTRUCTOR
    // =========================================================

    public FAReportResponseDTO() {

    }

    // =========================================================
    // PARAMETERIZED CONSTRUCTOR
    // =========================================================

    public FAReportResponseDTO(
            String message,
            String status,
            Long faHeaderId,
            Long faFinancialId,
            List<Long> fdByEmployerIds,
            List<Long> fdByRulesEngineIds,
            Long faSummaryId,
            List<Long> faFundInfoIds) {

        this.message = message;
        this.status = status;
        this.faHeaderId = faHeaderId;
        this.faFinancialId = faFinancialId;
        this.fdByEmployerIds = fdByEmployerIds;
        this.fdByRulesEngineIds = fdByRulesEngineIds;
        this.faSummaryId = faSummaryId;
        this.faFundInfoIds = faFundInfoIds;
    }

    // =========================================================
    // GETTERS & SETTERS
    // =========================================================

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getFaHeaderId() {
        return faHeaderId;
    }

    public void setFaHeaderId(Long faHeaderId) {
        this.faHeaderId = faHeaderId;
    }

    public Long getFaFinancialId() {
        return faFinancialId;
    }

    public void setFaFinancialId(Long faFinancialId) {
        this.faFinancialId = faFinancialId;
    }

    public List<Long> getFdByEmployerIds() {
        return fdByEmployerIds;
    }

    public void setFdByEmployerIds(List<Long> fdByEmployerIds) {
        this.fdByEmployerIds = fdByEmployerIds;
    }

    public List<Long> getFdByRulesEngineIds() {
        return fdByRulesEngineIds;
    }

    public void setFdByRulesEngineIds(List<Long> fdByRulesEngineIds) {
        this.fdByRulesEngineIds = fdByRulesEngineIds;
    }

    public Long getFaSummaryId() {
        return faSummaryId;
    }

    public void setFaSummaryId(Long faSummaryId) {
        this.faSummaryId = faSummaryId;
    }

    public List<Long> getFaFundInfoIds() {
        return faFundInfoIds;
    }

    public void setFaFundInfoIds(List<Long> faFundInfoIds) {
        this.faFundInfoIds = faFundInfoIds;
    }
}