package com.mtl.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "mtl_tenant")
public class MTL_Tenant extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tenant_id")
    private Long id;

    @Column(name = "tenant_name")
    private String tenantName;

    @Column(name = "tenant_code")
    private String tenantCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id")
    private MTL_Employer employer;

    @Column(name = "status")
    private Boolean status;
    private String primaryEmail;
    private String secondaryEmail;
    private String primaryContactNumber;
    private String secondaryContactNumber;
    private boolean isActive;
    private LocalDateTime createdOn;
    private LocalDateTime updatedOn;
    private Long createdBy;
    private Long updatedBy;




}
