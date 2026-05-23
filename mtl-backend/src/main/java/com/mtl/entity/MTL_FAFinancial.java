package com.mtl.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_fa_financial")
public class MTL_FAFinancial extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fa_financial_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tenant_id")
    private MTL_Tenant tenant;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "fa_header_id", nullable = false)
	@JsonBackReference("faheader-fafinancial")
	private MTL_FAHeader faHeader;

    @Column(name = "bank_account_info_id")
    private Long bankAccountInfoId;

    @Column(name = "fa_financial_process_status_id")
    private Long faFinancialProcessStatusId;

    @Column(name = "payment_type_id")
    private Long paymentTypeId;

    @Column(name = "payment_type_code")
    private String paymentTypeCode;

    @Column(name = "fa_financial_status_id")
    private Long faFinancialStatusId;

    @Column(name = "payment_date")
    private LocalDate paymentDate;

    @Column(name = "deposited_date")
    private LocalDate depositedDate;

    @Column(name = "amount", precision = 18, scale = 3)
    private BigDecimal amount;

    @Column(name = "transaction_ref_no", length = 100)
    private String transactionRefNo;

    @Column(name = "payable_to")
    private Long payableTo;

    @Column(name = "bank_account_no", length = 50)
    private String bankAccountNo;

    @Column(name = "check_reference_no", length = 50)
    private String checkReferenceNo;

    @Column(name = "mail_to", length = 250)
    private String mailTo;

    @Column(name = "instructions", length = 500)
    private String instructions;

    @Column(name = "record_status", length = 20)
    private String recordStatus;

}
