package com.mtl.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "mtl_agreement_mapping")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MTL_Agreement_Mapping {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    @Column(name = "mapping_id")
	    private Long id;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "employer_id")
	    private MTL_Employer employer;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "customer_id")
	    private MTL_Customer customer;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "agreement_id")
	    private MTL_Agreement agreement;

	    @Column(name = "status")
	    private Boolean status;
	
}
