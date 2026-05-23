package com.mtl.service.impl;

import java.io.File;
import java.io.FileNotFoundException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.ResourceUtils;

import com.mtl.dto.ColumnPair;
import com.mtl.dto.EmployeeRowEntity;
import com.mtl.dto.FAFinancialDTO;
import com.mtl.dto.FAHeaderDTO;
import com.mtl.dto.FARSummaryDTO;
import com.mtl.dto.FARecordDTO;
import com.mtl.dto.InvoiceDto;
import com.mtl.dto.PaymentCouponDto;
import com.mtl.entity.MTL_Agreement;
import com.mtl.entity.MTL_AgreementFundMapping;
import com.mtl.entity.MTL_Customer;
import com.mtl.entity.MTL_CustomerEmployerAgreementMapping;
import com.mtl.entity.MTL_Employer;
import com.mtl.entity.MTL_FAHeader;
import com.mtl.entity.MTL_FARecord;
import com.mtl.entity.MTL_JobClass;
import com.mtl.entity.MTL_Member;
import com.mtl.enumeration.InvoiceFormat;
import com.mtl.repository.MTL_AgreementFundMappingRepository;
import com.mtl.repository.MTL_CustomerEmployerAgreementMappingRepo;
import com.mtl.repository.MTL_FAHeaderRepository;
import com.mtl.repository.MTL_FARecordRepository;
import com.mtl.repository.MTL_JobClassRepository;
import com.mtl.repository.MemberRepository;
import com.mtl.service.ReportService;

import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Service
public class ReportServiceImpl implements ReportService {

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
	public byte[] exportPaymentCoupon(InvoiceDto invoiceDto) throws FileNotFoundException, JRException {
		if (invoiceDto.getInvoiceFormat().equals(InvoiceFormat.PDF)) {
			File file = ResourceUtils.getFile("classpath:templates/Payment_Coupon_Report.jrxml");
			JasperReport jasperReport = JasperCompileManager.compileReport(file.getAbsolutePath());
			JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(Collections.emptyList());

			FAHeaderDTO faHeaderDto = invoiceDto.getFaReport().getFaHeader();
			FAFinancialDTO faFinancial = invoiceDto.getFaReport().getFaFinancial();
			Map<Long, String> jobClassMap = jobClassRepository.findAll().stream()
					.collect(Collectors.toMap(R -> R.getId(), MTL_JobClass::getJobClassName));
			Long agreementId;
			Long employerId;
			Long customerId;
			if (invoiceDto.getFaHeaderId() != null) {
				MTL_FAHeader faHeader = faHeaderRepository.findById(invoiceDto.getFaHeaderId()).orElseThrow();
				agreementId = faHeader.getAgreementId();
				employerId = faHeader.getEmployerId();
				customerId = faHeader.getCustomerId();
			} else {
				agreementId = faHeaderDto.getMtlAgreementId();
				employerId = faHeaderDto.getMtlEmployerId();
				customerId = faHeaderDto.getMtlCustomerId();
			}
			Map<String, Object> parameters = new HashMap<>();
			MTL_CustomerEmployerAgreementMapping custEmplAgreement = customerEmployerAgreementMappingRepo
					.findByCustomerIdAndEmployerIdAndAgreementId(customerId, employerId, agreementId);

			List<MTL_AgreementFundMapping> agreementFundDetails = agreementFundMappingRepository
					.findAllById(agreementId);

			List<String> staticHeaders = Arrays.asList("ID", "J/C", "HOURS");

			List<String> dynamicHeaders = agreementFundDetails.stream().map(r -> r.getFundType().getFundTypeCode())
					.toList();
			PaymentCouponDto paymentCouponDto = new PaymentCouponDto();
			if (custEmplAgreement == null) {
				paymentCouponDto.setEmployerId("EMP1001");
				paymentCouponDto.setAddress("123 Main Street");
				paymentCouponDto.setCityStateZip("Dallas, TX 75001");
				paymentCouponDto.setPhone("(214) 555-1234");
				paymentCouponDto.setFederalID("12-3456789");

				// Customer Details
				paymentCouponDto.setCustomerName("John Smith");
				paymentCouponDto.setEmployerName("ABC Construction LLC");

				paymentCouponDto.setReportPeriod("May 2026");
				paymentCouponDto.setEdiReference("EDI-REF-20260523");
				paymentCouponDto.setAgreementName("Standard Labor Agreement");
				paymentCouponDto.setAgreementCode("AGR-5001");
				paymentCouponDto.setReportType("Monthly Report");
				paymentCouponDto.setJobClassType("Electrician");
				paymentCouponDto.setDateFinalized("05/23/2026");
				paymentCouponDto.setEmployerNotes("Payment processed successfully.");

				paymentCouponDto.setPaymentAmount("$1,500.00");
				paymentCouponDto.setCreditAmount("$200.00");
				paymentCouponDto.setBalanceAmount("$1,300.00");

				paymentCouponDto.setPaymentType("Check");
				paymentCouponDto.setPaymentDate("05/23/2026");

				paymentCouponDto.setPayableTo("ABC Benefits Fund");
				paymentCouponDto.setMailTo("ABC Benefits Fund\n" + "PO Box 4567\n" + "Dallas, TX 75001");
			} else {
				MTL_Employer employer = custEmplAgreement.getEmployer();
				MTL_Customer customer = custEmplAgreement.getCustomer();
				MTL_Agreement agreement = custEmplAgreement.getAgreement();
				paymentCouponDto.setEmployerId(employer.getEmployerCode());
				paymentCouponDto.setEmployerName(employer.getEmployerName());
				paymentCouponDto.setAddress("123 Main Street");
				paymentCouponDto.setCityStateZip("Dallas, TX 75001");
				paymentCouponDto.setPhone("(214) 555-1234");
				paymentCouponDto.setFederalID("12-3456789");
				// defaults if needed
				paymentCouponDto.setReportPeriod(faHeaderDto.getMtlWorkPeriodEndDate().toString());
				paymentCouponDto.setEdiReference(faFinancial.getMtlTransactionRefNo());
				paymentCouponDto.setAgreementName(agreement.getAgreementName());
				paymentCouponDto.setAgreementCode(agreement.getAgreementCode());
				paymentCouponDto.setReportType(faHeaderDto.getMtlReportTypesId().toString());
				paymentCouponDto.setJobClassType("All");
				paymentCouponDto.setDateFinalized(faFinancial.getMtldateFinalised());
				paymentCouponDto.setEmployerNotes(faFinancial.getMtlEmployeeNotes());

				// --- Payment Section ---
				BigDecimal paymentAmount = faFinancial.getMtlAmount();
				BigDecimal creditAmount = BigDecimal.ZERO;
				BigDecimal balanceAmount = paymentAmount.subtract(creditAmount);
				paymentCouponDto.setPaymentAmount("-$ " + paymentAmount);
				paymentCouponDto.setCreditAmount("-$" + creditAmount);
				paymentCouponDto.setBalanceAmount("-$" + balanceAmount);
				paymentCouponDto.setPaymentType(faFinancial.getMtlPaymentTypeId().toString());
				paymentCouponDto.setPaymentDate(faFinancial.getMtlPaymentDate().toString());
				paymentCouponDto.setPayableTo(customer.getCustomerName());
				paymentCouponDto.setMailTo(faFinancial.getMtlMailTo());
			}
			// FIX 1: Was adding staticHeaders twice before
			List<String> headerList = new ArrayList<>();
			headerList.addAll(staticHeaders);
			headerList.addAll(dynamicHeaders);
			// Result: ["ID", "J/C", "HOURS", "HW", "Pen", "Ann"]

			// --- GROUP FARecordDTOs BY MEMBER ---
			Map<Long, List<FARecordDTO>> groupedByMember = invoiceDto.getFaReport().getFars().getFarList().stream()
					.collect(Collectors.groupingBy(FARecordDTO::getMemberId));

			List<List<List<String>>> rawEmployeesData = new ArrayList<>();

			for (Map.Entry<Long, List<FARecordDTO>> entry : groupedByMember.entrySet()) {
				List<FARecordDTO> memberRecords = entry.getValue();

				FARecordDTO stRecord = memberRecords.stream()
						.filter(r -> r.getStHours() != null && r.getStHours().compareTo(BigDecimal.ZERO) > 0)
						.findFirst().orElse(memberRecords.get(0));

				FARecordDTO otRecord = memberRecords.stream()
						.filter(r -> r.getOtHours() != null && r.getOtHours().compareTo(BigDecimal.ZERO) > 0)
						.findFirst().orElse(memberRecords.get(0));

				FARecordDTO dtRecord = memberRecords.stream()
						.filter(r -> r.getDtHours() != null && r.getDtHours().compareTo(BigDecimal.ZERO) > 0)
						.findFirst().orElse(memberRecords.get(0));

				Long mtlEmployerId = invoiceDto.getFaReport().getFaHeader().getMtlEmployerId();
				String jobClassCode = jobClassMap.getOrDefault(stRecord.getJobClassId(), "UNKNOWN");
				String otJobClassCode = jobClassMap.getOrDefault(otRecord.getJobClassId(), "UNKNOWN");
				String dtJobClassCode = jobClassMap.getOrDefault(dtRecord.getJobClassId(), "UNKNOWN");
				List<String> stRow = buildRow(mtlEmployerId, jobClassCode, stRecord.getStHours(), stRecord,
						agreementFundDetails);

				List<String> otRow = buildRow(mtlEmployerId, otJobClassCode, otRecord.getOtHours(), otRecord,
						agreementFundDetails);

				List<String> dtRow = buildRow(mtlEmployerId, dtJobClassCode, dtRecord.getDtHours(), dtRecord,
						agreementFundDetails);

				rawEmployeesData.add(Arrays.asList(stRow, otRow, dtRow));
			}

			// FIX 2: Declare masterMatrixDataList here
			List<List<ColumnPair>> masterMatrixDataList = new ArrayList<>();

			// Grand totals array: index 0 = HOURS, index 1..N = dynamic fund columns
			// Size = headerList.size() - 2 (skip "ID" and "J/C")
			int[] columnGrandTotals = new int[headerList.size() - 2];

			// --- LOOP THROUGH EACH EMPLOYEE ---
			for (List<List<String>> empData : rawEmployeesData) {
				List<String> stRow = empData.get(0);
				List<String> otRow = empData.get(1);
				List<String> dtRow = empData.get(2);

				int stHours = new BigDecimal(stRow.get(2)).intValue();
				int otHours = new BigDecimal(otRow.get(2)).intValue();
				int dtHours = new BigDecimal(dtRow.get(2)).intValue();
				int totalHoursSum = stHours + otHours + dtHours;

				// Accumulate Grand Total for Hours (columnGrandTotals index 0)
				columnGrandTotals[0] += totalHoursSum;

				// ST row: show ID + J/C + all values as-is
				List<String> displayStRow = new ArrayList<>(stRow);

				// FIX 3: Build OT/DT display rows dynamically instead of hardcoded indices
				List<String> displayOtRow = new ArrayList<>();
				displayOtRow.add(""); // ID blank
				displayOtRow.add(""); // J/C blank
				for (int i = 2; i < headerList.size(); i++) {
					displayOtRow.add(otRow.get(i));
				}

				List<String> displayDtRow = new ArrayList<>();
				displayDtRow.add(""); // ID blank
				displayDtRow.add(""); // J/C blank
				for (int i = 2; i < headerList.size(); i++) {
					displayDtRow.add(dtRow.get(i));
				}

				// Total row starts with blank ID, "Total:", and totalHoursSum
				List<String> totalRow = new ArrayList<>(Arrays.asList("", "Total:", String.valueOf(totalHoursSum)));

				// Dynamic fund column totals: ST(hours * rate) + OT(hours * rate) + DT(hours *
				// rate)
				for (int i = 3; i < headerList.size(); i++) {
					int stCalculated = stHours * new BigDecimal(stRow.get(i)).intValue();
					int otCalculated = otHours * new BigDecimal(otRow.get(i)).intValue();
					int dtCalculated = dtHours * new BigDecimal(dtRow.get(i)).intValue();
					int combinedTotal = stCalculated + otCalculated + dtCalculated;

					totalRow.add(String.valueOf(combinedTotal));

					// Accumulate into grand totals (offset by 2: skip ID + J/C)
					columnGrandTotals[i - 2] += combinedTotal;
				}

				masterMatrixDataList.add(buildPairsRow(headerList, displayStRow));
				masterMatrixDataList.add(buildPairsRow(headerList, displayOtRow));
				masterMatrixDataList.add(buildPairsRow(headerList, displayDtRow));
				masterMatrixDataList.add(buildPairsRow(headerList, totalRow));
			}

			// FIX 4: Grand total row must have headerList.size() values
			// staticHeaders = ["ID", "J/C", "HOURS"] so:
			// index 0 = "Grand Totals" (ID col), index 1 = "" (J/C col), index 2..N =
			// computed totals
			List<String> grandTotalRowValues = new ArrayList<>();
			grandTotalRowValues.add("Grand Totals"); // ID column
			grandTotalRowValues.add(""); // J/C column blank
			for (int total : columnGrandTotals) {
				grandTotalRowValues.add(String.valueOf(total));
			}
			// grandTotalRowValues size now = 2 + (headerList.size() - 2) =
			// headerList.size() ✓

			parameters.put("GRAND_TOTALS_LIST", buildPairsRow(headerList, grandTotalRowValues));
			parameters.put("MATRIX_DATA_LIST", masterMatrixDataList);
			parameters.put("paymentCoupon", paymentCouponDto);
			parameters.put("logoPath",
					"/Users/deepak-hoffensoft/git/m-microservice/MTL-Portal-Service/src/main/resources/templates/MusgroveLogo.png");

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

			return JasperExportManager.exportReportToPdf(jasperPrint);
		} else {
			return null;
		}
	}

	@Override
	public byte[] memberContributionInvoice(InvoiceDto invoiceDto) throws FileNotFoundException, JRException {
		if (invoiceDto.getInvoiceFormat().equals(InvoiceFormat.PDF)) {
			File file = ResourceUtils.getFile("classpath:templates/Employee_Report.jrxml");
			JasperReport jasperReport = JasperCompileManager.compileReport(file.getAbsolutePath());
			Map<String, Object> parameters = new HashMap<>();
			FAHeaderDTO faHeaderDto = invoiceDto.getFaReport().getFaHeader();
			FAFinancialDTO faFinancial = invoiceDto.getFaReport().getFaFinancial();
			Long agreementId;
			Long employerId;
			Long customerId;
			List<FARecordDTO> farList;

			FARSummaryDTO farSummaryDTO = invoiceDto.getFaReport().getFars();
			if (invoiceDto.getFaHeaderId() != null) {
				MTL_FAHeader faHeader = faHeaderRepository.findById(invoiceDto.getFaHeaderId()).orElseThrow();
				List<MTL_FARecord> fars = faRecordRepository.findAllById(faHeader.getId());
				agreementId = faHeader.getAgreementId();
				employerId = faHeader.getEmployerId();
				customerId = faHeader.getCustomerId();
				farList = fars.stream().map(far -> {
					FARecordDTO dto = new FARecordDTO();
					dto.setMemberId(far.getMtlMemberId());
					dto.setJobClassId(far.getMtlFundTypeJobClassId());
					dto.setStHours(far.getMtlStandardTime());
					dto.setOtHours(far.getMtlOverTime());
					dto.setDtHours(far.getMtlDoubleTime());
					dto.setGrossWages(far.getMtlGrossWages());
					return dto;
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

			List<String> staticHeaders = Arrays.asList("ID", "J/C", "HOURS");

			List<String> dynamicHeaders = agreementFundDetails.stream().map(r -> r.getFundType().getFundTypeCode())
					.toList();

			// --- FETCH SUPPORTING DATA ---
			Map<Long, String> jobClassMap = jobClassRepository.findAll().stream()
					.filter(r -> r.getId() != null && r.getJobClassCode() != null)
					.collect(Collectors.toMap(MTL_JobClass::getId, MTL_JobClass::getJobClassCode));

			Map<Long, String> memberSsnMap = memberRepository.findAll().stream()
					.filter(r -> r.getId() != null && r.getSsn() != null)
					.collect(Collectors.toMap(MTL_Member::getId, MTL_Member::getSsn));

			Map<Long, String> memberLastNameMap = memberRepository.findAll().stream()
					.filter(r -> r.getId() != null && r.getLastName() != null)
					.collect(Collectors.toMap(MTL_Member::getId, MTL_Member::getLastName));

			Map<Long, String> memberFirstNameMap = memberRepository.findAll().stream()
					.filter(r -> r.getId() != null && r.getFirstName() != null)
					.collect(Collectors.toMap(MTL_Member::getId, MTL_Member::getFirstName));

			Map<Long, String> memberMiMap = memberRepository.findAll().stream().filter(r -> r.getId() != null)
					.collect(Collectors.toMap(MTL_Member::getId,
							r -> r.getMiddleName() != null ? String.valueOf(r.getMiddleName()) : ""));

			// --- BUILD MEMBER LIST FROM FARecordDTO ---

			// Group by memberId — each member has ST + OT + DT records
			Map<Long, List<FARecordDTO>> groupMemberByFar = farList.stream()
					.collect(Collectors.groupingBy(FARecordDTO::getMemberId));

			int[] rowCounter = { 1 }; // Row number counter
			List<EmployeeRowEntity> memberList = new ArrayList<>();

			for (Map.Entry<Long, List<FARecordDTO>> entry : groupMemberByFar.entrySet()) {
				Long memberId = entry.getKey();
				List<FARecordDTO> records = entry.getValue();

				// --- RESOLVE HOURS PER PAY TYPE ---
				BigDecimal stHours = records.stream().map(FARecordDTO::getStHours).filter(h -> h != null)
						.reduce(BigDecimal.ZERO, BigDecimal::add);

				BigDecimal otHours = records.stream().map(FARecordDTO::getOtHours).filter(h -> h != null)
						.reduce(BigDecimal.ZERO, BigDecimal::add);

				BigDecimal dtHours = records.stream().map(FARecordDTO::getDtHours).filter(h -> h != null)
						.reduce(BigDecimal.ZERO, BigDecimal::add);

				// --- RESOLVE GROSS WAGES (sum all records for this member) ---
				BigDecimal grossWages = records.stream().map(FARecordDTO::getGrossWages).filter(w -> w != null)
						.reduce(BigDecimal.ZERO, BigDecimal::add);

				// --- RESOLVE MEMBER DETAILS FROM MAPS ---
				FARecordDTO firstRecord = records.get(0);

				String ssn = memberSsnMap.getOrDefault(memberId, "XXX-XX-0000");
				String lastName = memberLastNameMap.getOrDefault(memberId, "");
				String firstName = memberFirstNameMap.getOrDefault(memberId, "");
				String mi = memberMiMap.getOrDefault(memberId, "");
				String jobClass = jobClassMap.getOrDefault(firstRecord.getJobClassId(), "");

				// hourClass = jobClass code (same as J/C in your example)
				String hourClass = jobClass;

				// --- BUILD EmployeeRowEntity ---
				EmployeeRowEntity empRow = new EmployeeRowEntity(String.valueOf(rowCounter[0]++), // no -> "1", "2", ...
						ssn, // ssn -> "XXX-XX-7890"
						lastName, // lastName -> "Musgrove"
						firstName, // firstName -> "Lawrence"
						mi, // mi -> "C"
						hourClass, // hourClass -> "JC1"
						jobClass, // jobClass -> "JC1"
						stHours.toPlainString(), // hours -> ST hours
						otHours.toPlainString(), // otHours -> OT hours
						dtHours.toPlainString(), // dtHours -> DT hours
						"$" + grossWages.toPlainString() // amount -> "$50.00"
				);

				memberList.add(empRow);
			}

			//////////////////////////////////////////////
			// PAYMENT FUND SUMMARRY
			//////////////////////////////////////////////

			PaymentCouponDto paymentCouponDto = new PaymentCouponDto();
			if (custEmplAgreement == null) {
				paymentCouponDto.setEmployerId("EMP1001");
				paymentCouponDto.setAddress("123 Main Street");
				paymentCouponDto.setCityStateZip("Dallas, TX 75001");
				paymentCouponDto.setPhone("(214) 555-1234");
				paymentCouponDto.setFederalID("12-3456789");

				// Customer Details
				paymentCouponDto.setCustomerName("John Smith");
				paymentCouponDto.setEmployerName("ABC Construction LLC");

				paymentCouponDto.setReportPeriod("May 2026");
				paymentCouponDto.setEdiReference("EDI-REF-20260523");
				paymentCouponDto.setAgreementName("Standard Labor Agreement");
				paymentCouponDto.setAgreementCode("AGR-5001");
				paymentCouponDto.setReportType("Monthly Report");
				paymentCouponDto.setJobClassType("Electrician");
				paymentCouponDto.setDateFinalized("05/23/2026");
				paymentCouponDto.setEmployerNotes("Payment processed successfully.");
			} else {
				MTL_Employer employer = custEmplAgreement.getEmployer();
//			MTL_Customer customer = custEmplAgreement.getCustomer();
				MTL_Agreement agreement = custEmplAgreement.getAgreement();
				paymentCouponDto.setEmployerId(employer.getEmployerCode());
				paymentCouponDto.setEmployerName(employer.getEmployerName());
				paymentCouponDto.setAddress("123 Main Street");
				paymentCouponDto.setCityStateZip("Dallas, TX 75001");
				paymentCouponDto.setPhone("(214) 555-1234");
				paymentCouponDto.setFederalID("");

				// defaults if needed
				paymentCouponDto.setReportPeriod(faHeaderDto.getMtlWorkPeriodEndDate().toString());
				paymentCouponDto.setEdiReference(faFinancial.getMtlTransactionRefNo());
				paymentCouponDto.setAgreementName(agreement.getAgreementName());
				paymentCouponDto.setAgreementCode(agreement.getAgreementCode());
				paymentCouponDto.setReportType(faHeaderDto.getMtlReportTypesId().toString());
				paymentCouponDto.setJobClassType("All");
				paymentCouponDto.setDateFinalized(faFinancial.getMtldateFinalised());
				paymentCouponDto.setEmployerNotes(faFinancial.getMtlEmployeeNotes());
			}
			// FIX 1: Was adding staticHeaders twice before
			List<String> headerList = new ArrayList<>();
			headerList.addAll(staticHeaders);
			headerList.addAll(dynamicHeaders);
			// Result: ["ID", "J/C", "HOURS", "HW", "Pen", "Ann"]

			// --- GROUP FARecordDTOs BY MEMBER ---
			Map<Long, List<FARecordDTO>> groupedByMember = invoiceDto.getFaReport().getFars().getFarList().stream()
					.collect(Collectors.groupingBy(FARecordDTO::getMemberId));

			List<List<List<String>>> rawEmployeesData = new ArrayList<>();

			for (Map.Entry<Long, List<FARecordDTO>> entry : groupedByMember.entrySet()) {
				List<FARecordDTO> memberRecords = entry.getValue();

				FARecordDTO stRecord = memberRecords.stream()
						.filter(r -> r.getStHours() != null && r.getStHours().compareTo(BigDecimal.ZERO) > 0)
						.findFirst().orElse(memberRecords.get(0));

				FARecordDTO otRecord = memberRecords.stream()
						.filter(r -> r.getOtHours() != null && r.getOtHours().compareTo(BigDecimal.ZERO) > 0)
						.findFirst().orElse(memberRecords.get(0));

				FARecordDTO dtRecord = memberRecords.stream()
						.filter(r -> r.getDtHours() != null && r.getDtHours().compareTo(BigDecimal.ZERO) > 0)
						.findFirst().orElse(memberRecords.get(0));

				Long mtlEmployerId = invoiceDto.getFaReport().getFaHeader().getMtlEmployerId();
				String jobClassCode = jobClassNameMap.getOrDefault(stRecord.getJobClassId(), "UNKNOWN");
				String otJobClassCode = jobClassNameMap.getOrDefault(otRecord.getJobClassId(), "UNKNOWN");
				String dtJobClassCode = jobClassNameMap.getOrDefault(dtRecord.getJobClassId(), "UNKNOWN");
				List<String> stRow = buildRow(mtlEmployerId, jobClassCode, stRecord.getStHours(), stRecord,
						agreementFundDetails);

				List<String> otRow = buildRow(mtlEmployerId, otJobClassCode, otRecord.getOtHours(), otRecord,
						agreementFundDetails);

				List<String> dtRow = buildRow(mtlEmployerId, dtJobClassCode, dtRecord.getDtHours(), dtRecord,
						agreementFundDetails);

				rawEmployeesData.add(Arrays.asList(stRow, otRow, dtRow));
			}

			// FIX 2: Declare masterMatrixDataList here
			List<List<ColumnPair>> masterMatrixDataList = new ArrayList<>();

			// Grand totals array: index 0 = HOURS, index 1..N = dynamic fund columns
			// Size = headerList.size() - 2 (skip "ID" and "J/C")
			int[] columnGrandTotals = new int[headerList.size() - 2];

			// --- LOOP THROUGH EACH EMPLOYEE ---
			for (List<List<String>> empData : rawEmployeesData) {
				List<String> stRow = empData.get(0);
				List<String> otRow = empData.get(1);
				List<String> dtRow = empData.get(2);

				int stHours = new BigDecimal(stRow.get(2)).intValue();
				int otHours = new BigDecimal(otRow.get(2)).intValue();
				int dtHours = new BigDecimal(dtRow.get(2)).intValue();
				int totalHoursSum = stHours + otHours + dtHours;

				// Accumulate Grand Total for Hours (columnGrandTotals index 0)
				columnGrandTotals[0] += totalHoursSum;

				// ST row: show ID + J/C + all values as-is
				List<String> displayStRow = new ArrayList<>(stRow);

				// FIX 3: Build OT/DT display rows dynamically instead of hardcoded indices
				List<String> displayOtRow = new ArrayList<>();
				displayOtRow.add(""); // ID blank
				displayOtRow.add(""); // J/C blank
				for (int i = 2; i < headerList.size(); i++) {
					displayOtRow.add(otRow.get(i));
				}

				List<String> displayDtRow = new ArrayList<>();
				displayDtRow.add(""); // ID blank
				displayDtRow.add(""); // J/C blank
				for (int i = 2; i < headerList.size(); i++) {
					displayDtRow.add(dtRow.get(i));
				}

				// Total row starts with blank ID, "Total:", and totalHoursSum
				List<String> totalRow = new ArrayList<>(Arrays.asList("", "Total:", String.valueOf(totalHoursSum)));

				// Dynamic fund column totals: ST(hours * rate) + OT(hours * rate) + DT(hours *
				// rate)
				for (int i = 3; i < headerList.size(); i++) {
					int stCalculated = stHours * new BigDecimal(stRow.get(i)).intValue();
					int otCalculated = otHours * new BigDecimal(otRow.get(i)).intValue();
					int dtCalculated = dtHours * new BigDecimal(dtRow.get(i)).intValue();
					int combinedTotal = stCalculated + otCalculated + dtCalculated;

					totalRow.add(String.valueOf(combinedTotal));

					// Accumulate into grand totals (offset by 2: skip ID + J/C)
					columnGrandTotals[i - 2] += combinedTotal;
				}

				masterMatrixDataList.add(buildPairsRow(headerList, displayStRow));
				masterMatrixDataList.add(buildPairsRow(headerList, displayOtRow));
				masterMatrixDataList.add(buildPairsRow(headerList, displayDtRow));
				masterMatrixDataList.add(buildPairsRow(headerList, totalRow));
			}

			// =========================================================================
			// EXISTING GRAND TOTALS MATRIX FOR THE SECOND TABLE SUMMARY
			// =========================================================================
			List<String> grandTotalRowValues = new ArrayList<>();
			grandTotalRowValues.add("Grand Totals");
			grandTotalRowValues.add("");

			for (int total : columnGrandTotals) {
				grandTotalRowValues.add(String.valueOf(total));
			}

			parameters.put("GRAND_TOTALS_LIST", buildPairsRow(headerList, grandTotalRowValues));
			parameters.put("MATRIX_DATA_LIST", masterMatrixDataList);
			parameters.put("MEMBER_DATA_LIST", memberList);

			parameters.put("logoPath",
					"/Users/deepak-hoffensoft/git/m-microservice/MTL-Portal-Service/src/main/resources/templates/MusgroveLogo.png");

			JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

			return JasperExportManager.exportReportToPdf(jasperPrint);
		} else {
			return null;
		}
	}

	private List<String> buildRow(Long ssn, String jobClassId, BigDecimal hours, FARecordDTO record,
			List<MTL_AgreementFundMapping> fundMappings) {

		List<String> row = new ArrayList<>();

		// Static columns
		row.add(String.valueOf(ssn)); // ID
		row.add(String.valueOf(jobClassId)); // J/C
		row.add(hours.toPlainString()); // HOURS

		// Dynamic columns — one value per fund in order
		for (MTL_AgreementFundMapping mapping : fundMappings) {
			BigDecimal hourlyRate = mapping.getHourlyRate() != null ? BigDecimal.valueOf(mapping.getHourlyRate())
					: BigDecimal.ZERO;

			row.add(hourlyRate.toPlainString());
		}

		return row;
	}

	private static List<ColumnPair> buildPairsRow(List<String> headers, List<String> values) {
		List<ColumnPair> pairsRow = new ArrayList<>();
		for (int i = 0; i < headers.size(); i++) {
			pairsRow.add(new ColumnPair(headers.get(i), values.get(i)));
		}
		return pairsRow;
	}
}