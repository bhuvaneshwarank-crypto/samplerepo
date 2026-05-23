package com.mtl.entity;



import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_employer")
public class MTL_Employer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "employer_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private MTL_Tenant tenant;

    @ManyToOne
    @JoinColumn(name = "reporting_frequency_id")
    private MTL_ReportingFrequency reportingFrequency;

    @Column(name = "customer_code", length = 50)
    private String customerCode;

    @Column(name = "employer_code", length = 50)
    private String employerCode;

    @Column(name = "employer_name", length = 150)
    private String employerName;

    @Column(name = "primary_email", length = 150)
    private String primaryEmail;

    @Column(name = "secondary_email", length = 150)
    private String secondaryEmail;

    @Column(name = "primary_contact_number", length = 20)
    private String primaryContactNumber;

    @Column(name = "secondary_contact_number", length = 20)
    private String secondaryContactNumber;

    @Column(name = "effective_date")
    private LocalDateTime effectiveDate;

    @Column(name = "is_active")
    private Boolean isActive;

 
}
