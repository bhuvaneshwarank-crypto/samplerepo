package com.mtl.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "mtl_agreement")
public class MTL_Agreement {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "agreement_id")
	private Long id;

	@Column(name = "tenant_id", nullable = false)
	private Long tenantId;

	@Column(name = "agreement_code", length = 40)
	private String agreementCode;

	@Column(name = "agreement_name", length = 100)
	private String agreementName;

	@Column(name = "agreement_start_date")
	private LocalDate effectiveStartDate;

	@Column(name = "efective_end_date")
	private LocalDate effectiveEndDate;

	@Column(name = "is_active")
	private Boolean isActive;

	@Column(name = "notes", length = 250)
	private String notes;

}
