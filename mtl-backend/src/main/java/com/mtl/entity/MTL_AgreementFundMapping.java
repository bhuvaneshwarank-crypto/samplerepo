package com.mtl.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_agreement_fund_mapping")
public class MTL_AgreementFundMapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "agreement_fundtype_mapping_id")
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @ManyToOne
    @JoinColumn(name = "agreement_id")
    private MTL_Agreement agreement;

    @ManyToOne
    @JoinColumn(name = "fund_type_id")
    private MTL_FundType fundType;
    
    @Column(name = "hourly_rate")
    private Double hourlyRate;

    @Column(name = "is_active")
    private Boolean isActive;
}