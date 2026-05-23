package com.mtl.entity;




import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_fund_type")
public class MTL_FundType extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fund_type_id")
    private Long id;

    @Column(name = "tenant_id")
    private Long tenantId;

    @Column(name = "fund_type_name")
    private String fundTypeName;

    @Column(name = "fund_type_code")
    private String fundTypeCode;

    @Column(name = "status")
    private Boolean status;

    @Column(name = "is_annuity")
    private boolean isAnnuity;
}
