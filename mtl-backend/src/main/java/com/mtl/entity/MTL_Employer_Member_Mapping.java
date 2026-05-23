package com.mtl.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_employer_member_mapping")
public class MTL_Employer_Member_Mapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employer_member_mapping_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private MTL_Tenant tenant;

    @ManyToOne
    @JoinColumn(name = "employer_id")
    private MTL_Employer employer;

    @ManyToOne
    @JoinColumn(name = "member_id")
    private MTL_Member member;

    @Column(name = "MTL_StartDate")
    private LocalDate startDate;

    @Column(name = "MTL_EndDate")
    private LocalDate endDate;

    @Column(name = "MTL_IsActive")
    private Boolean isActive;

}
