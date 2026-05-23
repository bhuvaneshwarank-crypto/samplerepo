package com.mtl.entity;





import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_agreement_jobclass_mapping")
public class MTL_AgreementJobClassMapping extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agreement_id")
    private MTL_Agreement agreement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "job_class_id")
    private MTL_JobClass jobClass;

    @Column(name = "hourly_rate")
    private Double hourlyRate;

    @Column(name = "status")
    private Boolean status;
}