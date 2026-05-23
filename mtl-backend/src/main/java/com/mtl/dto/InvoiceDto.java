package com.mtl.dto;


import com.mtl.enumeration.InvoiceFormat;

import lombok.Data;

@Data
public class InvoiceDto {
	
	private FAReportRequestDTO faReport;
	private Long faHeaderId;
	private InvoiceFormat invoiceFormat;

}
