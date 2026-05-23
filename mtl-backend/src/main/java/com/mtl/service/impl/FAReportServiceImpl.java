package com.mtl.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mtl.dto.FAFinancialDTO;
import com.mtl.dto.FAHeaderDTO;
import com.mtl.dto.FARecordDTO;
import com.mtl.dto.FAReportRequestDTO;
import com.mtl.dto.FAReportResponseDTO;
import com.mtl.dto.FundCalculateDto;
import com.mtl.dto.REResponseDto;
import com.mtl.entity.MTL_FAFinancial;
import com.mtl.entity.MTL_FAHeader;
import com.mtl.entity.MTL_FARecord;
import com.mtl.entity.MTL_FASummary;
import com.mtl.entity.MTL_FDByEmployer;
import com.mtl.entity.MTL_FDByRulesEngine;
import com.mtl.entity.MTL_FDFundInfo;
import com.mtl.entity.MTL_Tenant;
import com.mtl.exception.ResourceNotFoundException;
import com.mtl.repository.FAFinancialRepository;
import com.mtl.repository.FAHeaderRepository;
import com.mtl.repository.FARecordRepository;
import com.mtl.repository.FASummaryRepository;
import com.mtl.repository.FDByEmployerRepository;
import com.mtl.repository.FDByRulesEngineRepository;
import com.mtl.repository.FDFundInfoRepository;
import com.mtl.service.FAReportService;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class FAReportServiceImpl implements FAReportService {

	private static final String STATUS_DRAFT = "DRAFT";
	private static final String STATUS_FINAL = "FINAL";

	@Autowired
	private FAHeaderRepository faHeaderRepository;

	@Autowired
	private FARecordRepository faRecordRepository;

	@Autowired
	private FAFinancialRepository faFinancialRepository;

	@Autowired
	private FDByEmployerRepository fdByEmployerRepository;

	@Autowired
	private FDByRulesEngineRepository fdByRulesEngineRepository;

	@Autowired
	private FASummaryRepository faSummaryRepository;

	@Autowired
	private FDFundInfoRepository fdFundInfoRepository;

	@Override
	public FAReportResponseDTO saveDraft(FAReportRequestDTO request) {
		return processFAReport(request, STATUS_DRAFT);
	}

	@Override
	public FAReportResponseDTO finalize(FAReportRequestDTO request) {
		validateFinalizeRequest(request);
		return processFAReport(request, STATUS_FINAL);
	}

	List<Long> fundInfoIds = new ArrayList<>();

	private FAReportResponseDTO processFAReport(FAReportRequestDTO request, String status) {

		FAReportResponseDTO response = new FAReportResponseDTO();

		BigDecimal totalGross = BigDecimal.ZERO;
		double totalStandardTime = 0.0;
		double totalOverTime = 0.0;
		double totalDoubleTime = 0.0;
		double overallTotalFundAmount = 0.0;

		List<Long> fdByEmployerIds = new ArrayList<>();
		List<Long> fdByRulesEngineIds = new ArrayList<>();

		MTL_FAFinancial financial = null;
		MTL_FASummary savedSummary = null;

		MTL_FDByEmployer savedEmployer;
		MTL_FDByRulesEngine savedRulesEngine;

		MTL_FAHeader faHeader = null;

		if (request.getFaHeader() != null) {
			faHeader = saveOrUpdateFAHeader(request.getFaHeader(), status);
			response.setFaHeaderId(faHeader.getId());
		}

		if (faHeader == null) {
			throw new IllegalArgumentException("FAHeader is required.");
		}

		if (request.getFars() != null && request.getFars().getFarList() != null
				&& !request.getFars().getFarList().isEmpty()) {

			faRecordRepository.deleteByFaHeader_Id(faHeader.getId());

			List<REResponseDto> fundCalcList = request.getFarFundCalculationList();

			for (FARecordDTO farDTO : request.getFars().getFarList()) {

				MTL_FARecord record = new MTL_FARecord();
				record.setTenant(tenantRef(faHeader.getTenantId()));
				record.setFaHeader(faHeader);
				record.setMtlMemberId(farDTO.getMemberId());
				record.setMtlFundTypeJobClassId(farDTO.getJobClassId());
				record.setMtlStandardTime(farDTO.getStHours());
				record.setMtlOverTime(farDTO.getOtHours());
				record.setMtlDoubleTime(farDTO.getDtHours());
				record.setMtlGrossWages(farDTO.getGrossWages());
				record.setMtlStatus(status);

				MTL_FARecord savedRecord = faRecordRepository.save(record);

				totalGross = totalGross.add(farDTO.getGrossWages() != null ? farDTO.getGrossWages() : BigDecimal.ZERO);

				if (fundCalcList != null && !fundCalcList.isEmpty()) {

					for (REResponseDto reDto : fundCalcList) {

						if (reDto.getMemberId() == null || !savedRecord.getMtlMemberId().equals(reDto.getMemberId())) {
							continue;
						}

						overallTotalFundAmount += reDto.getTotalFund();

						totalStandardTime += reDto.getStandardTimeHours();
						totalOverTime += reDto.getOverTimeHours();
						totalDoubleTime += reDto.getDoubleTimeHours();

						if (reDto.isAnnuityEdited()) {

							MTL_FDByEmployer employer = new MTL_FDByEmployer();
							employer.setTenantId(faHeader.getTenantId());
							employer.setFaHeaderId(faHeader.getId());
							employer.setTotalFundAmount(reDto.getTotalFund());

							savedEmployer = fdByEmployerRepository.save(employer);
							fdByEmployerIds.add(savedEmployer.getId());

							if (reDto.getFundCalculatedList() != null && !reDto.getFundCalculatedList().isEmpty()) {

								for (FundCalculateDto fundDto : reDto.getFundCalculatedList()) {

									MTL_FDFundInfo fundInfo = new MTL_FDFundInfo();
									fundInfo.setTenantId(faHeader.getTenantId());
									fundInfo.setFundTypeId(fundDto.getFundTypeId());
									fundInfo.setFundAmount(fundDto.getFundAmount());
									fundInfo.setEntityId(savedEmployer.getId());
									fundInfo.setEntityName("EMPLOYER");

									MTL_FDFundInfo savedFundInfo = fdFundInfoRepository.save(fundInfo);
									fundInfoIds.add(savedFundInfo.getId());
								}
							}
						} else {

							MTL_FDByRulesEngine rulesEngine = new MTL_FDByRulesEngine();
							rulesEngine.setTenantId(faHeader.getTenantId());
							rulesEngine.setFaHeaderId(faHeader.getId());
							rulesEngine.setTotalFundAmount(reDto.getTotalFund());

							savedRulesEngine = fdByRulesEngineRepository.save(rulesEngine);
							fdByRulesEngineIds.add(savedRulesEngine.getId());

							if (reDto.getFundCalculatedList() != null && !reDto.getFundCalculatedList().isEmpty()) {

								for (FundCalculateDto fundDto : reDto.getFundCalculatedList()) {

									MTL_FDFundInfo fundInfo = new MTL_FDFundInfo();
									fundInfo.setTenantId(faHeader.getTenantId());
									fundInfo.setFundTypeId(fundDto.getFundTypeId());
									fundInfo.setFundAmount(fundDto.getFundAmount());
									fundInfo.setEntityId(savedRulesEngine.getId());
									fundInfo.setEntityName("RULESENGINE");

									MTL_FDFundInfo savedFundInfo = fdFundInfoRepository.save(fundInfo);
									fundInfoIds.add(savedFundInfo.getId());
								}
							}
						}
					}
				}
			}
		}

		if (request.getFaFinancial() != null) {
			financial = saveOrUpdateFAFinancial(request.getFaFinancial(), faHeader, status);
			response.setFaFinancialId(financial.getId());
		}

		if (request.getFars() != null && request.getFars().getFarList() != null
				&& !request.getFars().getFarList().isEmpty()) {

			MTL_FASummary summary = new MTL_FASummary();
			summary.setTenantId(faHeader.getTenantId());
			summary.setFaHeaderId(faHeader.getId());
			summary.setTotalStandardTime(totalStandardTime);
			summary.setTotalOverTime(totalOverTime);
			summary.setTotalDoubleTime(totalDoubleTime);
			summary.setTotalGrossWages(totalGross);
			summary.setTotalAmount(overallTotalFundAmount);

			savedSummary = faSummaryRepository.save(summary);
			response.setFaSummaryId(savedSummary.getId());
		}

		response.setStatus(status);
		response.setMessage(
				STATUS_FINAL.equals(status) ? "Report finalized successfully." : "Draft saved successfully.");
		response.setFdByEmployerIds(fdByEmployerIds);
		response.setFdByRulesEngineIds(fdByRulesEngineIds);
		response.setFaFundInfoIds(fundInfoIds);

		return response;
	}

	private void validateFinalizeRequest(FAReportRequestDTO request) {

		if (request.getFaHeader() == null) {
			throw new IllegalArgumentException("FAHeader data is required.");
		}

		if (request.getFars() == null || request.getFars().getFarList() == null
				|| request.getFars().getFarList().isEmpty()) {
			throw new IllegalArgumentException("At least one FAR record required.");
		}

		if (request.getFaFinancial() == null) {
			throw new IllegalArgumentException("FAFinancial required.");
		}
	}

	private MTL_FAHeader saveOrUpdateFAHeader(FAHeaderDTO dto, String status) {

		MTL_FAHeader faHeader;

		if (dto.getMtlFAHeaderId() != null) {
			faHeader = faHeaderRepository.findById(dto.getMtlFAHeaderId()).orElseThrow(
					() -> new ResourceNotFoundException("FAHeader", "fa_header_id", dto.getMtlFAHeaderId()));
		} else {
			faHeader = new MTL_FAHeader();
		}

		faHeader.setTenantId(dto.getMtlTenantId());
		faHeader.setCustomerId(dto.getMtlCustomerId());
		faHeader.setEmployerId(dto.getMtlEmployerId());
		faHeader.setAgreementId(dto.getMtlAgreementId());
		faHeader.setFaHeaderStatusId(dto.getMtlFAHeaderStatusId());
		faHeader.setFaHeaderProcessStatusId(dto.getMtlFAHeaderProcessStatusId());
		faHeader.setReportingFrequencyId(dto.getMtlReportingFrequencyId());
		faHeader.setReportTypesId(dto.getMtlReportTypesId());
		faHeader.setWorkPeriodStartDate(dto.getMtlWorkPeriodStartDate());
		faHeader.setWorkPeriodEndDate(dto.getMtlWorkPeriodEndDate());
		faHeader.setRecordStatus(status);

		return faHeaderRepository.save(faHeader);
	}

	private MTL_FAFinancial saveOrUpdateFAFinancial(FAFinancialDTO dto, MTL_FAHeader faHeader, String status) {

		MTL_FAFinancial financial;

		if (dto.getMtlFAFinanceId() != null) {
			financial = faFinancialRepository.findById(dto.getMtlFAFinanceId()).orElseThrow(
					() -> new ResourceNotFoundException("FAFinancial", "fa_financial_id", dto.getMtlFAFinanceId()));
		} else {
			financial = new MTL_FAFinancial();
		}

		financial.setFaHeader(faHeader);
		financial.setTenant(tenantRef(dto.getMtlTenantId()));
		financial.setPaymentTypeId(dto.getMtlPaymentTypeId());
		financial.setPaymentTypeCode(dto.getMtlPaymentTypeCode());
		financial.setPaymentDate(dto.getMtlPaymentDate());
		financial.setAmount(dto.getMtlAmount());
		if (dto.getMtlPayableTo() != null && !dto.getMtlPayableTo().isBlank()) {
			try {
				financial.setPayableTo(Long.parseLong(dto.getMtlPayableTo()));
			} catch (NumberFormatException ignored) {
				// payableTo stored as Long in entity; DTO may carry non-numeric labels
			}
		}
		financial.setInstructions(dto.getMtlInstructions());
		financial.setFaFinancialProcessStatusId(dto.getMtlFAFinancialProcessStatusId());
		financial.setFaFinancialStatusId(dto.getMtlFAFinancialStatusId());
		financial.setTransactionRefNo(dto.getMtlTransactionRefNo());
		financial.setBankAccountInfoId(dto.getMtlBankAccountInfoId());
		financial.setCheckReferenceNo(dto.getMtlCheckReferenceNo());
		financial.setMailTo(dto.getMtlMailTo());
		financial.setRecordStatus(status);

		return faFinancialRepository.save(financial);
	}

	private MTL_Tenant tenantRef(Long tenantId) {
		if (tenantId == null) {
			return null;
		}
		MTL_Tenant tenant = new MTL_Tenant();
		tenant.setId(tenantId);
		return tenant;
	}

	@Override
	public MTL_FAHeader getFAHeaderById(Long id) {
		return faHeaderRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("FAHeader", "fa_header_id", id));
	}

	@Override
	public List<MTL_FAHeader> getAllFAHeaders() {
		return faHeaderRepository.findAll();
	}

	@Override
	public List<MTL_FAHeader> getDraftFAHeaders() {
		return faHeaderRepository.findByRecordStatus(STATUS_DRAFT);
	}

	@Override
	public List<MTL_FAHeader> getFinalFAHeaders() {
		return faHeaderRepository.findByRecordStatus(STATUS_FINAL);
	}

	@Override
	public List<MTL_FARecord> getFARsByFAHeaderId(Long faHeaderId) {
		return faRecordRepository.findByFaHeader_Id(faHeaderId);
	}

	@Override
	public MTL_FAFinancial getFinancialByFAHeaderId(Long faHeaderId) {
		return faFinancialRepository.findByFaHeader_Id(faHeaderId).stream().findFirst()
				.orElseThrow(() -> new ResourceNotFoundException("FAFinancial", "fa_header_id", faHeaderId));
	}

	@Override
	public List<MTL_FAFinancial> getAllFinancials() {
		return faFinancialRepository.findAll();
	}
}
