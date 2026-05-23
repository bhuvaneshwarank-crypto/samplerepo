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
@Table(name = "mtl_fd_by_rules_engine")
public class MTL_FDByRulesEngine extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fd_by_rules_engine_id")
	private Long id;

	@Column(name = "tenant_id")
	private Long tenantId;

	@Column(name = "fa_header_id")
	private Long faHeaderId;

	@Column(name = "total_fund_amount")
	private double totalFundAmount;

}