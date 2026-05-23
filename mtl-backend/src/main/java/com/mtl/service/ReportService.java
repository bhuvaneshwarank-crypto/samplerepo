package com.mtl.service;

import java.io.FileNotFoundException;

import com.mtl.dto.InvoiceDto;

import net.sf.jasperreports.engine.JRException;

public interface ReportService {
	
	byte[] exportPaymentCoupon(InvoiceDto couponDto) throws FileNotFoundException, JRException;

	byte[] memberContributionInvoice(InvoiceDto dto) throws FileNotFoundException, JRException;

}
