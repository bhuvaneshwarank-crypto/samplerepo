package com.mtl.entity;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Table(name = "MTL_FAHeaderStatus")
public class MTL_FAHeaderStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MTL_FAHeaderStatusId")
    private Long mtlFAHeaderStatusId;

    @Column(name = "MTL_TenantId", nullable = false)
    private Long mtlTenantId;

    @Column(name = "MTL_FAHeaderStatusCode", nullable = false, length = 20)
    private String mtlFAHeaderStatusCode;

    @Column(name = "MTL_FAHeaderStatusName", nullable = false, length = 50)
    private String mtlFAHeaderStatusName;

    @Column(name = "MTL_FAHeaderStatusDescription", length = 100)
    private String mtlFAHeaderStatusDescription;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MTL_CreatedOn")
    private Date mtlCreatedOn;

    @Column(name = "MTL_CreatedBy")
    private Long mtlCreatedBy;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "MTL_UpdatedOn")
    private Date mtlUpdatedOn;

    @Column(name = "MTL_UpdatedBy")
    private Long mtlUpdatedBy;

    public MTL_FAHeaderStatus() {
    }

	public Long getMtlFAHeaderStatusId() {
		return mtlFAHeaderStatusId;
	}

	public void setMtlFAHeaderStatusId(Long mtlFAHeaderStatusId) {
		this.mtlFAHeaderStatusId = mtlFAHeaderStatusId;
	}

	public Long getMtlTenantId() {
		return mtlTenantId;
	}

	public void setMtlTenantId(Long mtlTenantId) {
		this.mtlTenantId = mtlTenantId;
	}

	public String getMtlFAHeaderStatusCode() {
		return mtlFAHeaderStatusCode;
	}

	public void setMtlFAHeaderStatusCode(String mtlFAHeaderStatusCode) {
		this.mtlFAHeaderStatusCode = mtlFAHeaderStatusCode;
	}

	public String getMtlFAHeaderStatusName() {
		return mtlFAHeaderStatusName;
	}

	public void setMtlFAHeaderStatusName(String mtlFAHeaderStatusName) {
		this.mtlFAHeaderStatusName = mtlFAHeaderStatusName;
	}

	public String getMtlFAHeaderStatusDescription() {
		return mtlFAHeaderStatusDescription;
	}

	public void setMtlFAHeaderStatusDescription(String mtlFAHeaderStatusDescription) {
		this.mtlFAHeaderStatusDescription = mtlFAHeaderStatusDescription;
	}

	public Date getMtlCreatedOn() {
		return mtlCreatedOn;
	}

	public void setMtlCreatedOn(Date mtlCreatedOn) {
		this.mtlCreatedOn = mtlCreatedOn;
	}

	public Long getMtlCreatedBy() {
		return mtlCreatedBy;
	}

	public void setMtlCreatedBy(Long mtlCreatedBy) {
		this.mtlCreatedBy = mtlCreatedBy;
	}

	public Date getMtlUpdatedOn() {
		return mtlUpdatedOn;
	}

	public void setMtlUpdatedOn(Date mtlUpdatedOn) {
		this.mtlUpdatedOn = mtlUpdatedOn;
	}

	public Long getMtlUpdatedBy() {
		return mtlUpdatedBy;
	}

	public void setMtlUpdatedBy(Long mtlUpdatedBy) {
		this.mtlUpdatedBy = mtlUpdatedBy;
	}

}