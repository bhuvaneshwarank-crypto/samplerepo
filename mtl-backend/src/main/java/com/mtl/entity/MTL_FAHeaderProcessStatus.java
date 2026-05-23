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
@Table(name = "mtl_fa_header_process_status")
public class MTL_FAHeaderProcessStatus extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fa_header_process_status_id")
    private Long mtlFAHeaderProcessStatusId;

    @Column(name = "tenant_id", nullable = false)
    private Long mtlTenantId;

    @Column(name = "fa_header_process_status_code", nullable = false, length = 50)
    private String mtlFAHeaderProcessStatusCode;

    @Column(name = "fa_header_process_status_name", nullable = false, length = 50)
    private String mtlFAHeaderProcessStatusName;

    @Column(name = "description", length = 100)
    private String description;

}