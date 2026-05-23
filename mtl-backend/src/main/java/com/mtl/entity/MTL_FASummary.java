package com.mtl.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "mtl_fa_summary")
public class MTL_FASummary extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fa_summary_id")
	private Long id;

	@Column(name = "tenant_id")
	private Long tenantId;

	@Column(name = "fa_header_id")
	private Long faHeaderId;

	@Column(name = "total_standard_time")
	private double totalStandardTime;

	@Column(name = "total_over_time")
	private double totalOverTime;

	@Column(name = "total_double_time")
	private double totalDoubleTime;

	@Column(name = "total_gross_wages")
	private BigDecimal totalGrossWages;

	@Column(name = "total_amount")
	private double totalAmount;

}