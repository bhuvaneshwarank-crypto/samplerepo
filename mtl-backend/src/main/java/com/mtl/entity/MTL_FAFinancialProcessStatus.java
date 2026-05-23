package com.mtl.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "mtl_fafinancial_process_status")
public class MTL_FAFinancialProcessStatus extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fa_financial_process_status_id")
	private Long id;

	@ManyToOne
	@JoinColumn(name = "tenant_id")
	private MTL_Tenant tenant;

	@Column(name = "financial_process_status_code", nullable = false, length = 50)
	private String financialProcessStatusCode;

	@Column(name = "financial_process_status_name", nullable = false, length = 100)
	private String financialProcessStatusName;

	@Column(name = "description", length = 250)
	private String description;

	
}