package com.mtl.controller;

import java.io.FileNotFoundException;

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
import com.mtl.service.ReportService;

import net.sf.jasperreports.engine.JRException;

@RestController
@RequestMapping("/api/v1/invoice")
@CrossOrigin(origins = "*", allowedHeaders = "*", exposedHeaders = { "Content-Disposition", "Authorization",
		"Content-Type" })
public class InvoiceController {

	@Autowired
	private ReportService reportService;

	@PostMapping("/payment-coupon")
	public ResponseEntity<byte[]> paymentCoupon(@RequestBody InvoiceDto invoiceDto)
			throws FileNotFoundException, JRException {

		String fileName = "Payment-coupon-Invoice" + ".pdf";
		byte[] pdf = reportService.exportPaymentCoupon(invoiceDto);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION,
				ContentDisposition.attachment().filename(fileName).build().toString()).body(pdf);
	}

	@PostMapping("/member-contribution")
	public ResponseEntity<byte[]> memberContributionInvoice(@RequestBody InvoiceDto dto)
			throws FileNotFoundException, JRException {

		String fileName = "Memeber-contribution-Invoice" + ".pdf";
		byte[] bytes = reportService.memberContributionInvoice(dto);
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, fileName).body(bytes);
	}
}