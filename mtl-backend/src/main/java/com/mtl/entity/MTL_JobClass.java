package com.mtl.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_job_class")
public class MTL_JobClass extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "job_class_id")
    private Long id;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "job_class_name")
    private String jobClassName;

    @Column(name = "job_class_code")
    private String jobClassCode;

    @Column(name = "status")
    private Boolean status;
}
