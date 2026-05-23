package com.mtl.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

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

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "mtl_fa_record")
public class MTL_FARecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fa_record_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private MTL_Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fa_header_id")
    private MTL_FAHeader faHeader;

    @Column(name = "member_id")
    private Long mtlMemberId;

    @Column(name = "fund_type_job_class_id")
    private Long mtlFundTypeJobClassId;

    // Each row in the grid has these time/wage fields
    @Column(name = "standard_time", precision = 5, scale = 2)
    private BigDecimal mtlStandardTime;

    @Column(name = "over_time", precision = 5, scale = 2)
    private BigDecimal mtlOverTime;

    @Column(name = "double_time", precision = 5, scale = 2)
    private BigDecimal mtlDoubleTime;

    @Column(name = "gross_wages", precision = 12, scale = 2)
    private BigDecimal mtlGrossWages;

    // DRAFT or FINAL
    @Column(name = "status")
    private String mtlStatus;


}
