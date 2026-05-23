package com.mtl.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "mtl_fa_header")
public class MTL_FAHeader extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fa_header_id")
	private Long id;

	@Column(name = "tenant_id")
	private Long tenantId;

	@Column(name = "customer_id")
	private Long customerId;

	@Column(name = "employer_id")
	private Long employerId;

	@Column(name = "agreement_id")
	private Long agreementId;

	@Column(name = "fa_header_status_id")
	private Long faHeaderStatusId;

	@Column(name = "fa_header_process_status_id")
	private Long faHeaderProcessStatusId;

	@Column(name = "reporting_frequency_id")
	private Long reportingFrequencyId;

	@Column(name = "report_types_id")
	private Long reportTypesId;

	@Column(name = "work_period_start_date")
	private LocalDate workPeriodStartDate;

	@Column(name = "work_period_end_date")
	private LocalDate workPeriodEndDate;

	@Column(name = "record_status")
	private String recordStatus;

	@OneToMany(mappedBy = "faHeader", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonManagedReference("faheader-far")
	private List<MTL_FARecord> farList;

	@OneToMany(mappedBy = "faHeader", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	@JsonManagedReference("faheader-fafinancial")
	private List<MTL_FAFinancial> faFinancialList;

}
