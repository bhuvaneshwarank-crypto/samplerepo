package com.mtl.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.DefaultIndexedColorMap;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mtl.dto.InvoiceDto;
import com.mtl.dto.FAHeaderDTO;
import com.mtl.dto.FAFinancialDTO;
import com.mtl.dto.FARSummaryDTO;
import com.mtl.dto.FARecordDTO;
import com.mtl.dto.FundDetailDTO;
import com.mtl.dto.PaymentCouponDto;
import com.mtl.dto.EmployeeRowEntity;
import com.mtl.entity.MTL_Agreement;
import com.mtl.entity.MTL_AgreementFundMapping;
import com.mtl.entity.MTL_Customer;
import com.mtl.entity.MTL_CustomerEmployerAgreementMapping;
import com.mtl.entity.MTL_Employer;
import com.mtl.entity.MTL_FAHeader;
import com.mtl.entity.MTL_FARecord;
import com.mtl.entity.MTL_JobClass;
import com.mtl.entity.MTL_Member;
import com.mtl.repository.MTL_AgreementFundMappingRepository;
import com.mtl.repository.MTL_CustomerEmployerAgreementMappingRepo;
import com.mtl.repository.MTL_FAHeaderRepository;
import com.mtl.repository.MTL_FARecordRepository;
import com.mtl.repository.MTL_JobClassRepository;
import com.mtl.repository.MemberRepository;
import com.mtl.service.ExcelReportService;

@Service
public class ExcelReportServiceImpl implements ExcelReportService {

	@Autowired
	private MTL_AgreementFundMappingRepository agreementFundMappingRepository;

	@Autowired
	private MTL_JobClassRepository jobClassRepository;

	@Autowired
	private MTL_CustomerEmployerAgreementMappingRepo customerEmployerAgreementMappingRepo;

	@Autowired
	private MTL_FAHeaderRepository faHeaderRepository;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private MTL_FARecordRepository faRecordRepository;

	@Override
	public byte[] exportPaymentCouponExcel(InvoiceDto invoiceDto) throws IOException {
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Payment Coupon");
		sheet.setDisplayGridlines(true);

		Map<String, CellStyle> styles = createStyles(workbook);

		// --- RESOLVE DATA ---
		FAHeaderDTO faHeaderDto = invoiceDto.getFaReport().getFaHeader();
		FAFinancialDTO faFinancial = invoiceDto.getFaReport().getFaFinancial();
		Map<Long, String> jobClassMap = jobClassRepository.findAll().stream()
				.collect(Collectors.toMap(R -> R.getId(), MTL_JobClass::getJobClassName));

		Long agreementId;
		Long employerId;
		Long customerId;
		if (invoiceDto.getFaHeaderId() != null && invoiceDto.getFaHeaderId() > 0) {
			MTL_FAHeader faHeader = faHeaderRepository.findById(invoiceDto.getFaHeaderId()).orElseThrow();
			agreementId = faHeader.getAgreementId();
			employerId = faHeader.getEmployerId();
			customerId = faHeader.getCustomerId();
		} else {
			agreementId = faHeaderDto.getMtlAgreementId();
			employerId = faHeaderDto.getMtlEmployerId();
			customerId = faHeaderDto.getMtlCustomerId();
		}

		MTL_CustomerEmployerAgreementMapping custEmplAgreement = customerEmployerAgreementMappingRepo
				.findByCustomerIdAndEmployerIdAndAgreementId(customerId, employerId, agreementId);

		List<MTL_AgreementFundMapping> agreementFundDetails = agreementFundMappingRepository
				.findAllById(agreementId);

		PaymentCouponDto paymentCouponDto = new PaymentCouponDto();
		if (custEmplAgreement == null) {
			paymentCouponDto.setEmployerId("EMP1001");
			paymentCouponDto.setEmployerName("ABC Construction LLC");
			paymentCouponDto.setAddress("123 Main Street");
			paymentCouponDto.setCityStateZip("Dallas, TX 75001");
			paymentCouponDto.setPhone("(214) 555-1234");
			paymentCouponDto.setFederalID("12-3456789");
			paymentCouponDto.setCustomerName("Sheet Metal Workers' Local #44");
			paymentCouponDto.setReportPeriod("May 2026");
			paymentCouponDto.setEdiReference("EDI-REF-20260523");
			paymentCouponDto.setAgreementName("SMACNA Agreement");
			paymentCouponDto.setAgreementCode("AGR-5001");
			paymentCouponDto.setReportType("Regular");
			paymentCouponDto.setJobClassType("All");
			paymentCouponDto.setDateFinalized("05/23/2026");
			paymentCouponDto.setEmployerNotes("Payment processed successfully.");
			paymentCouponDto.setPaymentAmount("$1,500.00");
			paymentCouponDto.setCreditAmount("$0.00");
			paymentCouponDto.setBalanceAmount("$1,500.00");
			paymentCouponDto.setPaymentType("Check #1");
			paymentCouponDto.setPaymentDate("2026-05-20");
			paymentCouponDto.setPayableTo("Trust Fund");
			paymentCouponDto.setMailTo("Lawrence C. Musgrove Associates, Inc.\nP.O. Box 1789\nSalem, VA 24153\n8005526972");
		} else {
			MTL_Employer employer = custEmplAgreement.getEmployer();
			MTL_Customer customer = custEmplAgreement.getCustomer();
			MTL_Agreement agreement = custEmplAgreement.getAgreement();
			paymentCouponDto.setEmployerId(employer.getEmployerCode());
			paymentCouponDto.setEmployerName(employer.getEmployerName());
			paymentCouponDto.setAddress("123 Main Street");
			paymentCouponDto.setCityStateZip("Dallas, TX 75001");
			paymentCouponDto.setPhone("(214) 555-1234");
			paymentCouponDto.setFederalID("");
			paymentCouponDto.setCustomerName(customer.getCustomerName());
			paymentCouponDto.setReportPeriod(faHeaderDto.getMtlWorkPeriodStartDate().toString() + " - " + faHeaderDto.getMtlWorkPeriodEndDate().toString());
			paymentCouponDto.setEdiReference(faFinancial.getMtlTransactionRefNo());
			paymentCouponDto.setAgreementName(agreement.getAgreementName());
			paymentCouponDto.setAgreementCode(agreement.getAgreementCode());
			paymentCouponDto.setReportType(faHeaderDto.getMtlReportTypesId().toString());
			paymentCouponDto.setJobClassType("All");
			paymentCouponDto.setDateFinalized(faFinancial.getMtldateFinalised());
			paymentCouponDto.setEmployerNotes(faFinancial.getMtlEmployeeNotes());

			BigDecimal paymentAmount = faFinancial.getMtlAmount() != null ? faFinancial.getMtlAmount() : BigDecimal.ZERO;
			BigDecimal creditAmount = BigDecimal.ZERO;
			BigDecimal balanceAmount = paymentAmount.subtract(creditAmount);
			paymentCouponDto.setPaymentAmount("$" + paymentAmount);
			paymentCouponDto.setCreditAmount("$" + creditAmount);
			paymentCouponDto.setBalanceAmount("$" + balanceAmount);
			paymentCouponDto.setPaymentType(faFinancial.getMtlPaymentTypeCode() != null ? faFinancial.getMtlPaymentTypeCode() : "Check");
			paymentCouponDto.setPaymentDate(faFinancial.getMtlPaymentDate() != null ? faFinancial.getMtlPaymentDate().toString() : "");
			paymentCouponDto.setPayableTo(customer.getCustomerName());
			paymentCouponDto.setMailTo(faFinancial.getMtlMailTo());
		}

		// --- WRITE HEADER ---
		Row r0 = sheet.createRow(0);
		createCell(r0, 0, "Lawrence C. Musgrove Associates Inc.", styles.get("companyName"));
		createCell(r0, 7, "Lawrence C. Musgrove Associates, Inc.", styles.get("rightLabel"));

		Row r1 = sheet.createRow(1);
		createCell(r1, 7, "P.O. Box 1789", styles.get("rightLabel"));

		Row r2 = sheet.createRow(2);
		createCell(r2, 7, "Salem, VA 24153", styles.get("rightLabel"));

		Row r3 = sheet.createRow(3);
		createCell(r3, 7, "8005526972", styles.get("rightLabel"));

		Row r5 = sheet.createRow(5);
		r5.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 7));
		createCell(r5, 0, paymentCouponDto.getCustomerName(), styles.get("subtitle"));

		Row r6 = sheet.createRow(6);
		r6.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 7));
		createCell(r6, 0, paymentCouponDto.getAgreementName(), styles.get("subtitle"));

		Row r7 = sheet.createRow(7);
		r7.setHeightInPoints(24);
		sheet.addMergedRegion(new CellRangeAddress(7, 7, 0, 7));
		createCell(r7, 0, "Payment Coupon", styles.get("mainTitle"));

		// --- METADATA ---
		int metaRow = 9;
		Row mr1 = sheet.createRow(metaRow);
		createCell(mr1, 0, "Employer ID:", styles.get("boldLabel"));
		createCell(mr1, 1, paymentCouponDto.getEmployerId(), styles.get("text"));
		createCell(mr1, 5, "Report Period:", styles.get("boldLabel"));
		createCell(mr1, 6, paymentCouponDto.getReportPeriod(), styles.get("text"));

		Row mr2 = sheet.createRow(metaRow + 1);
		createCell(mr2, 0, "Contractor:", styles.get("boldLabel"));
		createCell(mr2, 1, paymentCouponDto.getEmployerName(), styles.get("text"));
		createCell(mr2, 5, "Agreement:", styles.get("boldLabel"));
		createCell(mr2, 6, paymentCouponDto.getAgreementName(), styles.get("text"));

		Row mr3 = sheet.createRow(metaRow + 2);
		createCell(mr3, 0, "Address:", styles.get("boldLabel"));
		createCell(mr3, 1, paymentCouponDto.getAddress() + ", " + paymentCouponDto.getCityStateZip(), styles.get("text"));
		createCell(mr3, 5, "Report Type:", styles.get("boldLabel"));
		createCell(mr3, 6, paymentCouponDto.getReportType(), styles.get("text"));

		Row mr4 = sheet.createRow(metaRow + 3);
		createCell(mr4, 0, "Phone:", styles.get("boldLabel"));
		createCell(mr4, 1, paymentCouponDto.getPhone(), styles.get("text"));
		createCell(mr4, 5, "Job Class Type:", styles.get("boldLabel"));
		createCell(mr4, 6, paymentCouponDto.getJobClassType(), styles.get("text"));

		// --- CONTRIBUTIONS GRID ---
		int gridStart = 15;
		Row bannerRow = sheet.createRow(gridStart);
		bannerRow.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(gridStart, gridStart, 0, 7));
		createCell(bannerRow, 0, "Contributions", styles.get("banner"));

		Row headerRow = sheet.createRow(gridStart + 1);
		headerRow.setHeightInPoints(24);
		List<String> headers = new ArrayList<>(Arrays.asList("ID", "Hours Class", "JC", "Hours"));
		for (MTL_AgreementFundMapping m : agreementFundDetails) {
			headers.add(m.getFundType().getFundTypeCode());
		}
		headers.add("Totals");

		for (int i = 0; i < headers.size(); i++) {
			createCell(headerRow, i, headers.get(i), styles.get("tableHeader"));
		}

		// Group FARList data
		List<FARecordDTO> farList = invoiceDto.getFaReport().getFars().getFarList();
		BigDecimal totalSt = farList.stream().map(FARecordDTO::getStHours).filter(x -> x != null).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal totalOt = farList.stream().map(FARecordDTO::getOtHours).filter(x -> x != null).reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal totalDt = farList.stream().map(FARecordDTO::getDtHours).filter(x -> x != null).reduce(BigDecimal.ZERO, BigDecimal::add);

		int curRow = gridStart + 2;

		BigDecimal grandTotalHours = BigDecimal.ZERO;
		BigDecimal[] grandTotalFunds = new BigDecimal[agreementFundDetails.size()];
		Arrays.fill(grandTotalFunds, BigDecimal.ZERO);
		BigDecimal grandTotalsSum = BigDecimal.ZERO;

		// We display three blocks for Payment Coupon: Regular, Overtime, Double Time
		List<String> hoursClasses = Arrays.asList("Regular", "Overtime", "Double Time");
		List<BigDecimal> hoursValues = Arrays.asList(totalSt, totalOt, totalDt);

		for (int k = 0; k < hoursClasses.size(); k++) {
			String hClass = hoursClasses.get(k);
			BigDecimal hours = hoursValues.get(k);

			// Rate Row
			Row rateRow = sheet.createRow(curRow++);
			createCell(rateRow, 0, String.valueOf(k + 1), styles.get("text"));
			createCell(rateRow, 1, hClass, styles.get("text"));
			createCell(rateRow, 2, "", styles.get("text"));
			createCell(rateRow, 3, hours.doubleValue(), styles.get("number"));

			// Calculated Row
			Row calcRow = sheet.createRow(curRow++);
			createCell(calcRow, 0, "", styles.get("text"));
			createCell(calcRow, 1, "", styles.get("text"));
			createCell(calcRow, 2, "", styles.get("text"));
			createCell(calcRow, 3, "", styles.get("text"));

			BigDecimal rowTotalSum = BigDecimal.ZERO;

			for (int f = 0; f < agreementFundDetails.size(); f++) {
				MTL_AgreementFundMapping fm = agreementFundDetails.get(f);
				BigDecimal rate = fm.getHourlyRate() != null ? BigDecimal.valueOf(fm.getHourlyRate()) : BigDecimal.ZERO;

				// Rate Row Fund Value
				createCell(rateRow, 4 + f, rate.doubleValue(), styles.get("number"));

				// Calculated Row Fund Value
				BigDecimal calculatedAmount = hours.multiply(rate).setScale(2, RoundingMode.HALF_UP);
				createCell(calcRow, 4 + f, calculatedAmount.doubleValue(), styles.get("number"));

				rowTotalSum = rowTotalSum.add(calculatedAmount);
				grandTotalFunds[f] = grandTotalFunds[f].add(calculatedAmount);
			}

			// Rate row total is empty
			createCell(rateRow, 4 + agreementFundDetails.size(), "", styles.get("text"));
			// Calc row total
			createCell(calcRow, 4 + agreementFundDetails.size(), rowTotalSum.doubleValue(), styles.get("currency"));

			grandTotalHours = grandTotalHours.add(hours);
			grandTotalsSum = grandTotalsSum.add(rowTotalSum);
		}

		// Grand Totals Row
		Row totalRow = sheet.createRow(curRow++);
		createCell(totalRow, 0, "Grand Totals:", styles.get("boldText"));
		createCell(totalRow, 1, "", styles.get("boldText"));
		createCell(totalRow, 2, "", styles.get("boldText"));
		createCell(totalRow, 3, grandTotalHours.doubleValue(), styles.get("boldNumber"));

		for (int f = 0; f < agreementFundDetails.size(); f++) {
			createCell(totalRow, 4 + f, grandTotalFunds[f].doubleValue(), styles.get("boldCurrency"));
		}
		createCell(totalRow, 4 + agreementFundDetails.size(), grandTotalsSum.doubleValue(), styles.get("boldCurrency"));

		// --- NOTIFICATION BANNER ---
		curRow += 2;
		Row dueRow = sheet.createRow(curRow++);
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 0, 7));
		createCell(dueRow, 0, "REPORT DUE ON THE 20th OF THE MONTH", styles.get("dueBanner"));

		Row memoRow = sheet.createRow(curRow++);
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 0, 7));
		createCell(memoRow, 0, "Be sure to include the EDI Reference Number " + paymentCouponDto.getEdiReference() + " in the Memo portion of check(s).", styles.get("centerNormal"));

		// --- PAYMENT DETAILS ---
		curRow += 2;
		Row payBannerRow = sheet.createRow(curRow++);
		payBannerRow.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 0, 7));
		createCell(payBannerRow, 0, "Make Payment(s) As Follows:", styles.get("banner"));

		Row payHeaderRow = sheet.createRow(curRow++);
		payHeaderRow.setHeightInPoints(20);
		createCell(payHeaderRow, 0, "Payment", styles.get("tableHeader"));
		createCell(payHeaderRow, 1, "Date", styles.get("tableHeader"));
		createCell(payHeaderRow, 2, "Amount Due", styles.get("tableHeader"));
		createCell(payHeaderRow, 3, "Payable To", styles.get("tableHeader"));
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 4, 5));
		createCell(payHeaderRow, 4, "Instructions", styles.get("tableHeader"));
		createCell(payHeaderRow, 5, "", styles.get("tableHeader"));
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 6, 7));
		createCell(payHeaderRow, 6, "Mail To", styles.get("tableHeader"));
		createCell(payHeaderRow, 7, "", styles.get("tableHeader"));

		Row payDataRow = sheet.createRow(curRow++);
		payDataRow.setHeightInPoints(60);
		createCell(payDataRow, 0, paymentCouponDto.getPaymentType(), styles.get("textTop"));
		createCell(payDataRow, 1, paymentCouponDto.getPaymentDate(), styles.get("textTop"));
		createCell(payDataRow, 2, paymentCouponDto.getBalanceAmount(), styles.get("textTopCurrency"));
		createCell(payDataRow, 3, paymentCouponDto.getPayableTo(), styles.get("textTop"));
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 4, 5));
		createCell(payDataRow, 4, "If not reporting via ACH, mail check and coupon copy to:", styles.get("textTop"));
		createCell(payDataRow, 5, "", styles.get("textTop"));
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 6, 7));
		createCell(payDataRow, 6, paymentCouponDto.getMailTo(), styles.get("textTop"));
		createCell(payDataRow, 7, "", styles.get("textTop"));

		// --- CERTIFICATION SECTION ---
		curRow += 2;
		Row notesRow = sheet.createRow(curRow++);
		createCell(notesRow, 0, "Employer Notes:", styles.get("boldLabel"));
		sheet.addMergedRegion(new CellRangeAddress(curRow - 1, curRow - 1, 1, 7));
		createCell(notesRow, 1, paymentCouponDto.getEmployerNotes(), styles.get("text"));

		curRow += 1;
		Row certRow = sheet.createRow(curRow);
		certRow.setHeightInPoints(40);
		sheet.addMergedRegion(new CellRangeAddress(curRow, curRow, 0, 7));
		createCell(certRow, 0, "In submitting this report, the undersigned certifies that the information contained in this report is correct and complete, that all compensated hours earned by all employed Sheet Metal Workers during the entire covered period are herein reported, and that the undersigned is bound by, and all payments reported herein are made under and pursuant to the appropriate written agreements applicable to the Trust Funds as required by Section 302 (c) (5) (B) of the Labor Management Relations Act.", styles.get("certText"));

		curRow += 2;
		Row sigRow = sheet.createRow(curRow++);
		createCell(sigRow, 0, "Signature:", styles.get("boldLabel"));
		createCell(sigRow, 1, "___________________________", styles.get("text"));

		createCell(sigRow, 3, "[ ] 1st Report in Area", styles.get("text"));
		createCell(sigRow, 5, "[ ] Last Report in Area", styles.get("text"));
		createCell(sigRow, 7, "[ ] Supplemental Report", styles.get("text"));

		// Adjust columns
		for (int i = 0; i < headers.size(); i++) {
			sheet.autoSizeColumn(i);
			sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1200);
		}

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		workbook.write(baos);
		workbook.close();
		return baos.toByteArray();
	}

	@Override
	public byte[] exportMemberContributionExcel(InvoiceDto invoiceDto) throws IOException {
		Workbook workbook = new XSSFWorkbook();
		Sheet sheet = workbook.createSheet("Member Contributions");
		sheet.setDisplayGridlines(true);

		Map<String, CellStyle> styles = createStyles(workbook);

		// --- RESOLVE DATA ---
		FAHeaderDTO faHeaderDto = invoiceDto.getFaReport().getFaHeader();
		FAFinancialDTO faFinancial = invoiceDto.getFaReport().getFaFinancial();

		Long agreementId;
		Long employerId;
		Long customerId;
		List<FARecordDTO> farList;

		FARSummaryDTO farSummaryDTO = invoiceDto.getFaReport().getFars();
		if (invoiceDto.getFaHeaderId() != null && invoiceDto.getFaHeaderId() > 0) {
			MTL_FAHeader faHeader = faHeaderRepository.findById(invoiceDto.getFaHeaderId()).orElseThrow();
			List<MTL_FARecord> fars = faRecordRepository.findAllById(faHeader.getId());
			agreementId = faHeader.getAgreementId();
			employerId = faHeader.getEmployerId();
			customerId = faHeader.getCustomerId();
			farList = fars.stream().map(far -> {
				FARecordDTO d = new FARecordDTO();
				d.setMemberId(far.getMtlMemberId());
				d.setJobClassId(far.getMtlFundTypeJobClassId());
				d.setStHours(far.getMtlStandardTime());
				d.setOtHours(far.getMtlOverTime());
				d.setDtHours(far.getMtlDoubleTime());
				d.setGrossWages(far.getMtlGrossWages());
				return d;
			}).toList();
		} else {
			agreementId = faHeaderDto.getMtlAgreementId();
			employerId = faHeaderDto.getMtlEmployerId();
			customerId = faHeaderDto.getMtlCustomerId();
			farList = farSummaryDTO.getFarList();
		}

		Map<Long, String> jobClassNameMap = jobClassRepository.findAll().stream()
				.collect(Collectors.toMap(R -> R.getId(), MTL_JobClass::getJobClassName));
		MTL_CustomerEmployerAgreementMapping custEmplAgreement = customerEmployerAgreementMappingRepo
				.findByCustomerIdAndEmployerIdAndAgreementId(customerId, employerId, agreementId);
		List<MTL_AgreementFundMapping> agreementFundDetails = agreementFundMappingRepository
				.findAllById(agreementId);

		Map<Long, String> jobClassMap = jobClassRepository.findAll().stream()
				.filter(r -> r.getId() != null && r.getJobClassCode() != null)
				.collect(Collectors.toMap(MTL_JobClass::getId, MTL_JobClass::getJobClassCode));

		Map<Long, String> memberSsnMap = memberRepository.findAll().stream()
				.filter(r -> r.getId() != null && r.getSsn() != null)
				.collect(Collectors.toMap(MTL_Member::getId, r -> String.valueOf(r.getSsn())));

		Map<Long, String> memberLastNameMap = memberRepository.findAll().stream()
				.filter(r -> r.getId() != null && r.getLastName() != null)
				.collect(Collectors.toMap(MTL_Member::getId, MTL_Member::getLastName));

		Map<Long, String> memberFirstNameMap = memberRepository.findAll().stream()
				.filter(r -> r.getId() != null && r.getFirstName() != null)
				.collect(Collectors.toMap(MTL_Member::getId, MTL_Member::getFirstName));

		Map<Long, String> memberMiMap = memberRepository.findAll().stream().filter(r -> r.getId() != null)
				.collect(Collectors.toMap(MTL_Member::getId,
						r -> r.getMiddleName() != null ? String.valueOf(r.getMiddleName()) : ""));

		PaymentCouponDto paymentCouponDto = new PaymentCouponDto();
		if (custEmplAgreement == null) {
			paymentCouponDto.setEmployerId("EMP1001");
			paymentCouponDto.setEmployerName("ABC Construction Pvt Ltd");
			paymentCouponDto.setAddress("123 Main Street");
			paymentCouponDto.setCityStateZip("Dallas, TX 75001");
			paymentCouponDto.setPhone("(214) 555-1234");
			paymentCouponDto.setFederalID("");
			paymentCouponDto.setCustomerName("Sheet Metal Workers' Local #44");
			paymentCouponDto.setReportPeriod("05/01/2026 - 05/16/2026");
			paymentCouponDto.setEdiReference("EDI-REF-20260523");
			paymentCouponDto.setAgreementName("SMACNA Agreement");
			paymentCouponDto.setAgreementCode("AGR-3001");
			paymentCouponDto.setReportType("Regular");
			paymentCouponDto.setJobClassType("All");
			paymentCouponDto.setDateFinalized("05/23/2026");
			paymentCouponDto.setEmployerNotes("Payment processed successfully.");
		} else {
			MTL_Employer employer = custEmplAgreement.getEmployer();
			MTL_Agreement agreement = custEmplAgreement.getAgreement();
			paymentCouponDto.setEmployerId(employer.getEmployerCode());
			paymentCouponDto.setEmployerName(employer.getEmployerName());
			paymentCouponDto.setAddress("123 Main Street");
			paymentCouponDto.setCityStateZip("Dallas, TX 75001");
			paymentCouponDto.setPhone("(214) 555-1234");
			paymentCouponDto.setFederalID("");
			paymentCouponDto.setCustomerName(custEmplAgreement.getCustomer().getCustomerName());
			paymentCouponDto.setReportPeriod(faHeaderDto.getMtlWorkPeriodStartDate().toString() + " - " + faHeaderDto.getMtlWorkPeriodEndDate().toString());
			paymentCouponDto.setEdiReference(faFinancial.getMtlTransactionRefNo());
			paymentCouponDto.setAgreementName(agreement.getAgreementName());
			paymentCouponDto.setAgreementCode(agreement.getAgreementCode());
			paymentCouponDto.setReportType(faHeaderDto.getMtlReportTypesId().toString());
			paymentCouponDto.setJobClassType("All");
			paymentCouponDto.setDateFinalized(faFinancial.getMtldateFinalised());
			paymentCouponDto.setEmployerNotes(faFinancial.getMtlEmployeeNotes());
		}

		// --- WRITE HEADER ---
		Row r0 = sheet.createRow(0);
		createCell(r0, 0, "Lawrence C. Musgrove Associates Inc.", styles.get("companyName"));
		createCell(r0, 10, "Lawrence C. Musgrove Associates, Inc.", styles.get("rightLabel"));

		Row r1 = sheet.createRow(1);
		createCell(r1, 10, "P.O. Box 1789", styles.get("rightLabel"));

		Row r2 = sheet.createRow(2);
		createCell(r2, 10, "Salem, VA 24153", styles.get("rightLabel"));

		Row r3 = sheet.createRow(3);
		createCell(r3, 0, paymentCouponDto.getEmployerName(), styles.get("companyNameLarge"));

		Row r5 = sheet.createRow(5);
		r5.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(5, 5, 0, 10));
		createCell(r5, 0, paymentCouponDto.getCustomerName(), styles.get("subtitle"));

		Row r6 = sheet.createRow(6);
		r6.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(6, 6, 0, 10));
		createCell(r6, 0, paymentCouponDto.getAgreementName(), styles.get("subtitle"));

		Row r7 = sheet.createRow(7);
		r7.setHeightInPoints(24);
		sheet.addMergedRegion(new CellRangeAddress(7, 7, 0, 10));
		createCell(r7, 0, "Employer Reporting Form", styles.get("mainTitle"));

		// --- METADATA ---
		int metaRow = 9;
		Row mr1 = sheet.createRow(metaRow);
		createCell(mr1, 0, "Employer ID:", styles.get("boldLabel"));
		createCell(mr1, 1, paymentCouponDto.getEmployerId(), styles.get("text"));
		createCell(mr1, 5, "Federal ID Number:", styles.get("boldLabel"));
		createCell(mr1, 6, paymentCouponDto.getFederalID(), styles.get("text"));

		Row mr2 = sheet.createRow(metaRow + 1);
		createCell(mr2, 0, "Contractor:", styles.get("boldLabel"));
		createCell(mr2, 1, paymentCouponDto.getEmployerName(), styles.get("text"));
		createCell(mr2, 5, "Report Period:", styles.get("boldLabel"));
		createCell(mr2, 6, paymentCouponDto.getReportPeriod(), styles.get("text"));

		Row mr3 = sheet.createRow(metaRow + 2);
		createCell(mr3, 0, "Address:", styles.get("boldLabel"));
		createCell(mr3, 1, paymentCouponDto.getAddress() + ", " + paymentCouponDto.getCityStateZip(), styles.get("text"));
		createCell(mr3, 5, "Agreement:", styles.get("boldLabel"));
		createCell(mr3, 6, paymentCouponDto.getAgreementCode(), styles.get("text"));

		Row mr4 = sheet.createRow(metaRow + 3);
		createCell(mr4, 0, "Phone:", styles.get("boldLabel"));
		createCell(mr4, 1, paymentCouponDto.getPhone(), styles.get("text"));
		createCell(mr4, 5, "Report Type:", styles.get("boldLabel"));
		createCell(mr4, 6, paymentCouponDto.getReportType(), styles.get("text"));

		Row mr5 = sheet.createRow(metaRow + 4);
		createCell(mr5, 5, "Job Class Type:", styles.get("boldLabel"));
		createCell(mr5, 6, paymentCouponDto.getJobClassType(), styles.get("text"));

		// --- EMPLOYEES TABLE ---
		int empStart = 16;
		Row empBanner = sheet.createRow(empStart);
		empBanner.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(empStart, empStart, 0, 10));
		createCell(empBanner, 0, "Employees", styles.get("banner"));

		Row empHeader = sheet.createRow(empStart + 1);
		empHeader.setHeightInPoints(24);
		List<String> empHeaders = Arrays.asList("No.", "SSN", "Last Name", "First Name", "M", "Work Class", "Job Class", "Hours", "OT Hours", "DT Hours", "Amt.");
		for (int i = 0; i < empHeaders.size(); i++) {
			createCell(empHeader, i, empHeaders.get(i), styles.get("tableHeader"));
		}

		// Build Employee List
		Map<Long, List<FARecordDTO>> groupMemberByFar = farList.stream()
				.collect(Collectors.groupingBy(FARecordDTO::getMemberId));

		int rowCounter = 1;
		int curRow = empStart + 2;

		for (Map.Entry<Long, List<FARecordDTO>> entry : groupMemberByFar.entrySet()) {
			Long memberId = entry.getKey();
			List<FARecordDTO> records = entry.getValue();

			BigDecimal stHours = records.stream().map(FARecordDTO::getStHours).filter(h -> h != null).reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal otHours = records.stream().map(FARecordDTO::getOtHours).filter(h -> h != null).reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal dtHours = records.stream().map(FARecordDTO::getDtHours).filter(h -> h != null).reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal grossWages = records.stream().map(FARecordDTO::getGrossWages).filter(w -> w != null).reduce(BigDecimal.ZERO, BigDecimal::add);

			FARecordDTO firstRecord = records.get(0);
			String ssn = memberSsnMap.getOrDefault(memberId, "XXX-XX-0000");
			String lastName = memberLastNameMap.getOrDefault(memberId, "");
			String firstName = memberFirstNameMap.getOrDefault(memberId, "");
			String mi = memberMiMap.getOrDefault(memberId, "");
			String jClass = jobClassMap.getOrDefault(firstRecord.getJobClassId(), "");

			Row empRow = sheet.createRow(curRow++);
			createCell(empRow, 0, String.valueOf(rowCounter++), styles.get("text"));
			createCell(empRow, 1, ssn, styles.get("text"));
			createCell(empRow, 2, lastName, styles.get("text"));
			createCell(empRow, 3, firstName, styles.get("text"));
			createCell(empRow, 4, mi, styles.get("text"));
			createCell(empRow, 5, jClass, styles.get("text"));
			createCell(empRow, 6, jClass, styles.get("text"));
			createCell(empRow, 7, stHours.doubleValue(), styles.get("number"));
			createCell(empRow, 8, otHours.doubleValue(), styles.get("number"));
			createCell(empRow, 9, dtHours.doubleValue(), styles.get("number"));
			createCell(empRow, 10, grossWages.doubleValue(), styles.get("currency"));
		}

		// --- CONTRIBUTIONS TABLE ---
		curRow += 2;
		int contribStart = curRow;
		Row contribBanner = sheet.createRow(contribStart);
		contribBanner.setHeightInPoints(20);
		sheet.addMergedRegion(new CellRangeAddress(contribStart, contribStart, 0, 7));
		createCell(contribBanner, 0, "Contributions", styles.get("banner"));

		Row contribHeader = sheet.createRow(contribStart + 1);
		contribHeader.setHeightInPoints(24);
		List<String> headers = new ArrayList<>(Arrays.asList("ID", "Hours Class", "JC", "Hours"));
		for (MTL_AgreementFundMapping m : agreementFundDetails) {
			headers.add(m.getFundType().getFundTypeCode());
		}
		headers.add("Totals");

		for (int i = 0; i < headers.size(); i++) {
			createCell(contribHeader, i, headers.get(i), styles.get("tableHeader"));
		}

		curRow += 2;

		BigDecimal grandTotalHours = BigDecimal.ZERO;
		BigDecimal[] grandTotalFunds = new BigDecimal[agreementFundDetails.size()];
		Arrays.fill(grandTotalFunds, BigDecimal.ZERO);
		BigDecimal grandTotalsSum = BigDecimal.ZERO;

		int idx = 1;
		for (Map.Entry<Long, List<FARecordDTO>> entry : groupMemberByFar.entrySet()) {
			Long memberId = entry.getKey();
			List<FARecordDTO> records = entry.getValue();

			BigDecimal stHours = records.stream().map(FARecordDTO::getStHours).filter(h -> h != null).reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal otHours = records.stream().map(FARecordDTO::getOtHours).filter(h -> h != null).reduce(BigDecimal.ZERO, BigDecimal::add);
			BigDecimal dtHours = records.stream().map(FARecordDTO::getDtHours).filter(h -> h != null).reduce(BigDecimal.ZERO, BigDecimal::add);

			FARecordDTO firstRecord = records.get(0);
			String jClass = jobClassNameMap.getOrDefault(firstRecord.getJobClassId(), "");

			// ST Rate Row
			Row stRateRow = sheet.createRow(curRow++);
			createCell(stRateRow, 0, String.valueOf(idx++), styles.get("text"));
			createCell(stRateRow, 1, "Work", styles.get("text"));
			createCell(stRateRow, 2, jClass, styles.get("text"));
			createCell(stRateRow, 3, stHours.doubleValue(), styles.get("number"));

			// OT Rate Row
			Row otRateRow = sheet.createRow(curRow++);
			createCell(otRateRow, 0, "", styles.get("text"));
			createCell(otRateRow, 1, "", styles.get("text"));
			createCell(otRateRow, 2, "", styles.get("text"));
			createCell(otRateRow, 3, otHours.doubleValue(), styles.get("number"));

			// Calculated/Totals Row for this Member
			Row calcRow = sheet.createRow(curRow++);
			createCell(calcRow, 0, "", styles.get("text"));
			createCell(calcRow, 1, "", styles.get("text"));
			createCell(calcRow, 2, "", styles.get("text"));
			createCell(calcRow, 3, "", styles.get("text"));

			BigDecimal rowTotalSum = BigDecimal.ZERO;

			for (int f = 0; f < agreementFundDetails.size(); f++) {
				MTL_AgreementFundMapping fm = agreementFundDetails.get(f);
				BigDecimal rate = fm.getHourlyRate() != null ? BigDecimal.valueOf(fm.getHourlyRate()) : BigDecimal.ZERO;

				// ST & OT Rates
				createCell(stRateRow, 4 + f, rate.doubleValue(), styles.get("number"));
				createCell(otRateRow, 4 + f, rate.doubleValue(), styles.get("number"));

				// Calculated Fund Total = (ST + OT + DT) * Rate
				BigDecimal totalMemberHours = stHours.add(otHours).add(dtHours);
				BigDecimal calculatedAmount = totalMemberHours.multiply(rate).setScale(2, RoundingMode.HALF_UP);
				createCell(calcRow, 4 + f, calculatedAmount.doubleValue(), styles.get("boldNumber"));

				rowTotalSum = rowTotalSum.add(calculatedAmount);
				grandTotalFunds[f] = grandTotalFunds[f].add(calculatedAmount);
			}

			// Empty Totals for rate rows
			createCell(stRateRow, 4 + agreementFundDetails.size(), "", styles.get("text"));
			createCell(otRateRow, 4 + agreementFundDetails.size(), "", styles.get("text"));
			// Member calculated row total
			createCell(calcRow, 4 + agreementFundDetails.size(), rowTotalSum.doubleValue(), styles.get("boldCurrency"));

			grandTotalHours = grandTotalHours.add(stHours.add(otHours).add(dtHours));
			grandTotalsSum = grandTotalsSum.add(rowTotalSum);
		}

		// Grand Totals Row
		Row totalRow = sheet.createRow(curRow++);
		createCell(totalRow, 0, "Grand Totals:", styles.get("boldText"));
		createCell(totalRow, 1, "", styles.get("boldText"));
		createCell(totalRow, 2, "", styles.get("boldText"));
		createCell(totalRow, 3, grandTotalHours.doubleValue(), styles.get("boldNumber"));

		for (int f = 0; f < agreementFundDetails.size(); f++) {
			createCell(totalRow, 4 + f, grandTotalFunds[f].doubleValue(), styles.get("boldCurrency"));
		}
		createCell(totalRow, 4 + agreementFundDetails.size(), grandTotalsSum.doubleValue(), styles.get("boldCurrency"));

		// Adjust columns
		for (int i = 0; i < empHeaders.size(); i++) {
			sheet.autoSizeColumn(i);
			sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1200);
		}

		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		workbook.write(baos);
		workbook.close();
		return baos.toByteArray();
	}

	private Cell createCell(Row row, int column, String value, CellStyle style) {
		Cell cell = row.createCell(column);
		cell.setCellValue(value != null ? value : "");
		if (style != null) {
			cell.setCellStyle(style);
		}
		return cell;
	}

	private Cell createCell(Row row, int column, double value, CellStyle style) {
		Cell cell = row.createCell(column);
		cell.setCellValue(value);
		if (style != null) {
			cell.setCellStyle(style);
		}
		return cell;
	}

	private Map<String, CellStyle> createStyles(Workbook wb) {
		Map<String, CellStyle> styles = new HashMap<>();

		Font defaultFont = wb.createFont();
		defaultFont.setFontName("Calibri");
		defaultFont.setFontHeightInPoints((short) 10);

		Font boldFont = wb.createFont();
		boldFont.setFontName("Calibri");
		boldFont.setFontHeightInPoints((short) 10);
		boldFont.setBold(true);

		Font headerFont = wb.createFont();
		headerFont.setFontName("Calibri");
		headerFont.setFontHeightInPoints((short) 10);
		headerFont.setBold(true);
		headerFont.setColor(IndexedColors.WHITE.getIndex());

		Font titleFont = wb.createFont();
		titleFont.setFontName("Calibri");
		titleFont.setFontHeightInPoints((short) 16);
		titleFont.setBold(true);

		Font subtitleFont = wb.createFont();
		subtitleFont.setFontName("Calibri");
		subtitleFont.setFontHeightInPoints((short) 12);
		subtitleFont.setBold(true);

		Font companyFont = wb.createFont();
		companyFont.setFontName("Calibri");
		companyFont.setFontHeightInPoints((short) 11);
		companyFont.setBold(true);

		Font companyLargeFont = wb.createFont();
		companyLargeFont.setFontName("Calibri");
		companyLargeFont.setFontHeightInPoints((short) 14);
		companyLargeFont.setBold(true);

		CellStyle companyStyle = wb.createCellStyle();
		companyStyle.setFont(companyFont);
		styles.put("companyName", companyStyle);

		CellStyle companyLargeStyle = wb.createCellStyle();
		companyLargeStyle.setFont(companyLargeFont);
		styles.put("companyNameLarge", companyLargeStyle);

		CellStyle rightLabelStyle = wb.createCellStyle();
		rightLabelStyle.setFont(defaultFont);
		rightLabelStyle.setAlignment(HorizontalAlignment.RIGHT);
		styles.put("rightLabel", rightLabelStyle);

		CellStyle subtitleStyle = wb.createCellStyle();
		subtitleStyle.setFont(subtitleFont);
		subtitleStyle.setAlignment(HorizontalAlignment.CENTER);
		styles.put("subtitle", subtitleStyle);

		CellStyle mainTitleStyle = wb.createCellStyle();
		mainTitleStyle.setFont(titleFont);
		mainTitleStyle.setAlignment(HorizontalAlignment.CENTER);
		styles.put("mainTitle", mainTitleStyle);

		CellStyle boldLabelStyle = wb.createCellStyle();
		boldLabelStyle.setFont(boldFont);
		styles.put("boldLabel", boldLabelStyle);

		// Custom Premium RGB Colors
		byte[] rgbDarkBlue = new byte[]{(byte) 31, (byte) 73, (byte) 125};
		byte[] rgbLightBlue = new byte[]{(byte) 211, (byte) 223, (byte) 238};

		XSSFColor darkBlueColor = new XSSFColor(rgbDarkBlue, null);
		XSSFColor lightBlueColor = new XSSFColor(rgbLightBlue, null);

		XSSFCellStyle bannerStyle = (XSSFCellStyle) wb.createCellStyle();
		bannerStyle.setFont(boldFont);
		bannerStyle.setFillForegroundColor(lightBlueColor);
		bannerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		bannerStyle.setAlignment(HorizontalAlignment.LEFT);
		bannerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		bannerStyle.setBorderTop(BorderStyle.THIN);
		bannerStyle.setBorderBottom(BorderStyle.THIN);
		bannerStyle.setBorderLeft(BorderStyle.THIN);
		bannerStyle.setBorderRight(BorderStyle.THIN);
		styles.put("banner", bannerStyle);

		XSSFCellStyle tableHeaderStyle = (XSSFCellStyle) wb.createCellStyle();
		tableHeaderStyle.setFont(headerFont);
		tableHeaderStyle.setFillForegroundColor(darkBlueColor);
		tableHeaderStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		tableHeaderStyle.setAlignment(HorizontalAlignment.CENTER);
		tableHeaderStyle.setVerticalAlignment(VerticalAlignment.CENTER);
		tableHeaderStyle.setBorderTop(BorderStyle.THIN);
		tableHeaderStyle.setBorderBottom(BorderStyle.THIN);
		tableHeaderStyle.setBorderLeft(BorderStyle.THIN);
		tableHeaderStyle.setBorderRight(BorderStyle.THIN);
		styles.put("tableHeader", tableHeaderStyle);

		CellStyle textStyle = wb.createCellStyle();
		textStyle.setFont(defaultFont);
		textStyle.setBorderTop(BorderStyle.THIN);
		textStyle.setBorderBottom(BorderStyle.THIN);
		textStyle.setBorderLeft(BorderStyle.THIN);
		textStyle.setBorderRight(BorderStyle.THIN);
		styles.put("text", textStyle);

		CellStyle textTopStyle = wb.createCellStyle();
		textTopStyle.setFont(defaultFont);
		textTopStyle.setVerticalAlignment(VerticalAlignment.TOP);
		textTopStyle.setWrapText(true);
		textTopStyle.setBorderTop(BorderStyle.THIN);
		textTopStyle.setBorderBottom(BorderStyle.THIN);
		textTopStyle.setBorderLeft(BorderStyle.THIN);
		textTopStyle.setBorderRight(BorderStyle.THIN);
		styles.put("textTop", textTopStyle);

		DataFormat df = wb.createDataFormat();

		CellStyle numberStyle = wb.createCellStyle();
		numberStyle.setFont(defaultFont);
		numberStyle.setDataFormat(df.getFormat("#,##0.00"));
		numberStyle.setAlignment(HorizontalAlignment.RIGHT);
		numberStyle.setBorderTop(BorderStyle.THIN);
		numberStyle.setBorderBottom(BorderStyle.THIN);
		numberStyle.setBorderLeft(BorderStyle.THIN);
		numberStyle.setBorderRight(BorderStyle.THIN);
		styles.put("number", numberStyle);

		CellStyle currencyStyle = wb.createCellStyle();
		currencyStyle.setFont(defaultFont);
		currencyStyle.setDataFormat(df.getFormat("$#,##0.00"));
		currencyStyle.setAlignment(HorizontalAlignment.RIGHT);
		currencyStyle.setBorderTop(BorderStyle.THIN);
		currencyStyle.setBorderBottom(BorderStyle.THIN);
		currencyStyle.setBorderLeft(BorderStyle.THIN);
		currencyStyle.setBorderRight(BorderStyle.THIN);
		styles.put("currency", currencyStyle);

		CellStyle textTopCurrencyStyle = wb.createCellStyle();
		textTopCurrencyStyle.setFont(defaultFont);
		textTopCurrencyStyle.setDataFormat(df.getFormat("$#,##0.00"));
		textTopCurrencyStyle.setAlignment(HorizontalAlignment.RIGHT);
		textTopCurrencyStyle.setVerticalAlignment(VerticalAlignment.TOP);
		textTopCurrencyStyle.setBorderTop(BorderStyle.THIN);
		textTopCurrencyStyle.setBorderBottom(BorderStyle.THIN);
		textTopCurrencyStyle.setBorderLeft(BorderStyle.THIN);
		textTopCurrencyStyle.setBorderRight(BorderStyle.THIN);
		styles.put("textTopCurrency", textTopCurrencyStyle);

		CellStyle boldTextStyle = wb.createCellStyle();
		boldTextStyle.setFont(boldFont);
		boldTextStyle.setBorderTop(BorderStyle.THIN);
		boldTextStyle.setBorderBottom(BorderStyle.DOUBLE);
		boldTextStyle.setBorderLeft(BorderStyle.THIN);
		boldTextStyle.setBorderRight(BorderStyle.THIN);
		styles.put("boldText", boldTextStyle);

		CellStyle boldNumberStyle = wb.createCellStyle();
		boldNumberStyle.setFont(boldFont);
		boldNumberStyle.setDataFormat(df.getFormat("#,##0.00"));
		boldNumberStyle.setAlignment(HorizontalAlignment.RIGHT);
		boldNumberStyle.setBorderTop(BorderStyle.THIN);
		boldNumberStyle.setBorderBottom(BorderStyle.DOUBLE);
		boldNumberStyle.setBorderLeft(BorderStyle.THIN);
		boldNumberStyle.setBorderRight(BorderStyle.THIN);
		styles.put("boldNumber", boldNumberStyle);

		CellStyle boldCurrencyStyle = wb.createCellStyle();
		boldCurrencyStyle.setFont(boldFont);
		boldCurrencyStyle.setDataFormat(df.getFormat("$#,##0.00"));
		boldCurrencyStyle.setAlignment(HorizontalAlignment.RIGHT);
		boldCurrencyStyle.setBorderTop(BorderStyle.THIN);
		boldCurrencyStyle.setBorderBottom(BorderStyle.DOUBLE);
		boldCurrencyStyle.setBorderLeft(BorderStyle.THIN);
		boldCurrencyStyle.setBorderRight(BorderStyle.THIN);
		styles.put("boldCurrency", boldCurrencyStyle);

		CellStyle dueBannerStyle = wb.createCellStyle();
		Font redBoldFont = wb.createFont();
		redBoldFont.setFontName("Calibri");
		redBoldFont.setFontHeightInPoints((short) 11);
		redBoldFont.setBold(true);
		redBoldFont.setColor(IndexedColors.RED.getIndex());
		dueBannerStyle.setFont(redBoldFont);
		dueBannerStyle.setAlignment(HorizontalAlignment.CENTER);
		styles.put("dueBanner", dueBannerStyle);

		CellStyle centerNormalStyle = wb.createCellStyle();
		centerNormalStyle.setFont(defaultFont);
		centerNormalStyle.setAlignment(HorizontalAlignment.CENTER);
		styles.put("centerNormal", centerNormalStyle);

		CellStyle certStyle = wb.createCellStyle();
		Font smallFont = wb.createFont();
		smallFont.setFontName("Calibri");
		smallFont.setFontHeightInPoints((short) 7);
		certStyle.setFont(smallFont);
		certStyle.setWrapText(true);
		certStyle.setAlignment(HorizontalAlignment.LEFT);
		styles.put("certText", certStyle);

		return styles;
	}
}
