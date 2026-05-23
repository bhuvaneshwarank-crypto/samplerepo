package com.mtl.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "mtl_fa_financial_status")
public class MTL_FAFinancialStatus {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fa_financial_status_id")
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long mtlTenantId;

	@Column(name = "fa_financial_status_code", nullable = false, length = 20)
	private String financialProcessStatusCode;

	@Column(name = "fa_financial_status_name", nullable = false, length = 50)
	private String financialProcessStatusName;

	@Column(name = "description", length = 100)
	private String description;


}