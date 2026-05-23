package com.mtl.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_fund_type_job_class_mapping")
public class MTL_FundTypeJobClassMapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fund_type_job_class_id")
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "fund_type_id")
    private Long fundTypeId;

    @Column(name = "job_class_id")
    private Long jobClassId;

    @Column(name = "is_active")
    private Boolean isActive;

   
}   