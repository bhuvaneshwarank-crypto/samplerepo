package com.mtl.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mtl.dto.InvoiceDto;
import com.mtl.service.ExcelReportService;

@RestController
@RequestMapping("/api/v1/excel")
@CrossOrigin(origins = "*", allowedHeaders = "*", exposedHeaders = { "Content-Disposition", "Authorization",
		"Content-Type" })
public class ExcelReportController {

	@Autowired
	private ExcelReportService excelReportService;

	@PostMapping("/payment-coupon")
	public ResponseEntity<byte[]> paymentCoupon(@RequestBody InvoiceDto invoiceDto) throws IOException {

		String fileName = "Payment-coupon-Invoice.xlsx";
		byte[] excelBytes = excelReportService.exportPaymentCouponExcel(invoiceDto);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
				.body(excelBytes);
	}

	@PostMapping("/member-contribution")
	public ResponseEntity<byte[]> memberContributionInvoice(@RequestBody InvoiceDto dto) throws IOException {

		String fileName = "Member-contribution-Invoice.xlsx";
		byte[] excelBytes = excelReportService.exportMemberContributionExcel(dto);
		return ResponseEntity.ok()
				.contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
				.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
				.body(excelBytes);
	}
}
