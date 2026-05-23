package com.mtl.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.mtl.dto.*;
import com.mtl.entity.*;
import com.mtl.exception.ResourceNotFoundException;
import com.mtl.exception.ValidationException;
import com.mtl.repository.*;
import org.springframework.stereotype.Service;


@Service
public class AgreementServiceImpl implements AgreementService {

    private final CustomerEmployerAgreementMappingRepository agreementMappingRepository;
    private final MTL_FAHeaderRepository faHeaderRepository;
    private final MTL_AgreementJobClassMappingRepository agreementJobClassMappingRepository;
    private final MTL_AgreementFundMappingRepository agreementFundMappingRepository;
    private final MTL_AgreementRepository agreementRepository;
    private final MTL_ReportingFrequencyRepository reportingFrequencyRepository;

    public AgreementServiceImpl(CustomerEmployerAgreementMappingRepository agreementMappingRepository,
            MTL_FAHeaderRepository faHeaderRepository,
            MTL_AgreementJobClassMappingRepository agreementJobClassMappingRepository,
            MTL_AgreementFundMappingRepository agreementFundMappingRepository,
            MTL_AgreementRepository agreementRepository,
            MTL_ReportingFrequencyRepository reportingFrequencyRepository) {
        this.agreementMappingRepository = agreementMappingRepository;
        this.faHeaderRepository = faHeaderRepository;
        this.agreementJobClassMappingRepository = agreementJobClassMappingRepository;
        this.agreementFundMappingRepository = agreementFundMappingRepository;
        this.agreementRepository = agreementRepository;
        this.reportingFrequencyRepository = reportingFrequencyRepository;
    }


    @Override
    public AgreementDetailsResponse getAgreementDetails(Long employerId, Long customerId) {

        validateRequest(employerId, customerId);

        List<MTL_CustomerEmployerAgreementMapping> agreementMappings = agreementMappingRepository.findByEmployerIdAndCustomerCustomerIdAndStatusIsTrue(employerId, customerId);

        if (agreementMappings.isEmpty()) {
            throw new ResourceNotFoundException("No active agreements found for given employer and customer.");
        }

        List<AgreementDto> agreementDtoList = new ArrayList<>();

        for (MTL_CustomerEmployerAgreementMapping agreementMapping : agreementMappings) {
            AgreementDto agreementDto = buildAgreementDto(agreementMapping, employerId, customerId);
            agreementDtoList.add(agreementDto);
        }
        AgreementDetailsResponse response = new AgreementDetailsResponse();
        response.setAgreements(agreementDtoList);
        return response;
    }
    private void validateRequest(Long employerId, Long customerId) {
        if (employerId == null) {
            throw new ValidationException("Employer Id cannot be null");
        }
        if (customerId == null) {
            throw new ValidationException("Customer Id cannot be null");
        }
    }

    private AgreementDto buildAgreementDto(MTL_CustomerEmployerAgreementMapping agreementMapping, Long employerId, Long customerId) {
        MTL_Agreement agreement = agreementRepository.findById(agreementMapping.getAgreement().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Agreement details not found."));
        MTL_ReportingFrequency frequency = reportingFrequencyRepository.findById(agreementMapping.getReportingFrequency().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Reporting frequency not configured."));

        AgreementDto dto = new AgreementDto();
        dto.setAgreementId(agreement.getId());
        dto.setTenantId(agreement.getTenantId());
        dto.setAgreementName(agreement.getAgreementName());
        dto.setAgreementCode(agreement.getAgreementCode());
        if (agreement.getEffectiveStartDate() != null) {
            dto.setEffectiveStartDate(agreement.getEffectiveStartDate().atStartOfDay());
        }
        if (agreement.getEffectiveEndDate() != null) {
            dto.setEffectiveEndDate(agreement.getEffectiveEndDate().atStartOfDay());
        }
        dto.setWorkPeriod(buildWorkPeriod(employerId, customerId, agreement, frequency));
        dto.setFunds(buildFundList(agreement.getId()));
        dto.setJobClasses(buildJobClassList(agreement.getId()));
        return dto;
    }

    private WorkPeriodDto buildWorkPeriod(Long employerId, Long customerId, MTL_Agreement agreement, MTL_ReportingFrequency frequency) {
        List<MTL_FAHeader> faHeaders = faHeaderRepository.findByEmployerIdAndCustomerIdAndAgreementId(employerId, customerId, agreement.getId());
        MTL_FAHeader latestHeader = faHeaders.stream()
                        .max(Comparator.comparing(MTL_FAHeader::getWorkPeriodEndDate))
                        .orElse(null);
        if (latestHeader == null) {
            WorkPeriodDto workPeriodDto = generateInitialWorkPeriod(frequency.getFrequencyCode());
            workPeriodDto.setReportingFrequencyId(frequency.getId());
            workPeriodDto.setFrequencyCode(frequency.getFrequencyCode());
            workPeriodDto.setFrequencyName(frequency.getFrequencyName());
            return workPeriodDto;
        }
        return buildExistingWorkPeriod(latestHeader, frequency);
    }

    private WorkPeriodDto buildExistingWorkPeriod(MTL_FAHeader latestHeader, MTL_ReportingFrequency frequency) {
        LocalDate today = LocalDate.now();
        LocalDate previousStartDate = latestHeader.getWorkPeriodStartDate();
        LocalDate previousEndDate = latestHeader.getWorkPeriodEndDate();
        LocalDate currentStartDate = previousEndDate.plusDays(1);
        LocalDate currentEndDate = calculateEndDate(currentStartDate, frequency.getFrequencyCode());
        boolean previousWorkPeriodSubmitted = !today.isAfter(currentEndDate);
        WorkPeriodDto workPeriodDto = new WorkPeriodDto();
        workPeriodDto.setPreviousStartDate(previousStartDate);
        workPeriodDto.setPreviousEndDate(previousEndDate);
        workPeriodDto.setCurrentStartDate(currentStartDate);
        workPeriodDto.setCurrentEndDate(currentEndDate);
        workPeriodDto.setReportingFrequencyId(frequency.getId());
        workPeriodDto.setFrequencyCode(frequency.getFrequencyCode());
        workPeriodDto.setFrequencyName(frequency.getFrequencyName());
        workPeriodDto.setPreviousWorkPeriodSubmitted(previousWorkPeriodSubmitted);
        return workPeriodDto;
    }

    private WorkPeriodDto generateInitialWorkPeriod(String frequencyCode) {
        LocalDate today = LocalDate.now();
        LocalDate currentStartDate;
        LocalDate currentEndDate;
        if ("WEEKLY".equalsIgnoreCase(frequencyCode)) {
            currentStartDate = today;
            currentEndDate = currentStartDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
        }
        else if ("SEMI_MONTHLY".equalsIgnoreCase(frequencyCode)) {
            currentStartDate = today;
            if (today.getDayOfMonth() <= 15) {
                currentEndDate = today.withDayOfMonth(15);
            }
            else {
                currentEndDate = today.withDayOfMonth(today.lengthOfMonth());
            }
        }
        else if ("MONTHLY".equalsIgnoreCase(frequencyCode)) {
            currentStartDate = today;
            currentEndDate = today.withDayOfMonth(today.lengthOfMonth());
        }
        else {
            throw new ValidationException("Invalid reporting frequency.");
        }
        WorkPeriodDto workPeriodDto = new WorkPeriodDto();
        workPeriodDto.setCurrentStartDate(currentStartDate);
        workPeriodDto.setCurrentEndDate(currentEndDate);
        workPeriodDto.setPreviousWorkPeriodSubmitted(false);
        return workPeriodDto;
    }

    private LocalDate calculateEndDate(LocalDate startDate, String frequencyCode) {
        switch (frequencyCode.toUpperCase()) {
            case "WEEKLY":
                return startDate.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));
            case "SEMI_MONTHLY":
                if (startDate.getDayOfMonth() <= 15) {
                    return startDate.withDayOfMonth(15);
                }
                return startDate.withDayOfMonth(startDate.lengthOfMonth()
                );
            case "MONTHLY":
                return startDate.withDayOfMonth(startDate.lengthOfMonth());
            default:
                throw new ValidationException("Invalid reporting frequency.");
        }
    }

    private List<FundDto> buildFundList(Long agreementId) {
        return agreementFundMappingRepository.findActiveByAgreement(agreementId)
                .stream()
                .map(mapping -> {
                    MTL_FundType fundType = mapping.getFundType();
                    FundDto dto = new FundDto();
                    dto.setFundId(fundType.getId());
                    dto.setFundCode(fundType.getFundTypeCode());
                    dto.setFundType(fundType.getFundTypeCode());
                    dto.setFundName(fundType.getFundTypeName());
                    dto.setFundRate(mapping.getHourlyRate());
                    dto.setAnnuity(fundType.isAnnuity());
                    return dto;
                }).toList();
    }

    private List<JobClassDto> buildJobClassList(Long agreementId) {
        return agreementJobClassMappingRepository.findByAgreementIdAndStatusTrue(agreementId)
                .stream()
                .map(mapping -> {
                    MTL_JobClass jobClass = mapping.getJobClass();
                    JobClassDto dto = new JobClassDto();
                    dto.setJobClassId(jobClass.getId());
                    dto.setJobClassCode(jobClass.getJobClassCode());
                    dto.setJobClassName(jobClass.getJobClassName());
                    dto.setHourlyRate(mapping.getHourlyRate());
                    return dto;
                }).toList();
    }
}
