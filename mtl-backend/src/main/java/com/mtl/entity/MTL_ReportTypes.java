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
@Table(name = "mtl_report_types")
public class MTL_ReportTypes extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mtl_report_types_id")
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "report_code", nullable = false, length = 20)
    private String reportCode;

    @Column(name = "report_name", nullable = false, length = 100)
    private String reportName;

    @Column(name = "description", length = 100)
    private String description;

}