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
@Table(name = "mtl_fd_fund_info")
public class MTL_FDFundInfo extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "fa_fund_info_id")
	private Long id;

	@Column(name = "tenant_id")
	private Long tenantId;

	@Column(name = "fund_type_id")
	private Long fundTypeId;

	@Column(name = "entity_id")
	private Long entityId;

	@Column(name = "entity_name")
	private String entityName;

	@Column(name = "fund_amount")
	private double fundAmount;

}