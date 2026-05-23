package com.mtl.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mtl.dto.FundCalculateDto;
import com.mtl.dto.RERequestDto;
import com.mtl.dto.REResponseDto;
import com.mtl.entity.MTL_AgreementFundMapping;
import com.mtl.entity.MTL_AgreementJobClassMapping;
import com.mtl.repository.AgreementFundMappingRepsoitory;
import com.mtl.repository.AgreementJobClassMappingRepository;
import com.mtl.service.CalculationService;


@Service
public class CalculationServiceImpl implements CalculationService{

	@Autowired
	private AgreementFundMappingRepsoitory agreementFundMappingRepo;
	
	@Autowired
	private AgreementJobClassMappingRepository agreementJobClassMappingRepo;
	
	@Override
	public REResponseDto getCalculatedDetails(RERequestDto requestDto) {
		
		List<MTL_AgreementJobClassMapping> agreementJobClassMapping = agreementJobClassMappingRepo.getByAgreementId(requestDto.getAgreementId());
		
		MTL_AgreementJobClassMapping mapping = agreementJobClassMapping.stream()
												.filter(x->x.getJobClass().getId()
												.equals(requestDto.getJobClassId()))
												.findFirst().orElse(null);
		
		if(mapping == null) throw new RuntimeException("JobClass Mapping not found");
		
		Double totalHours = requestDto.getStHours() + requestDto.getOtHours() + requestDto.getDtHours();

		List<FundCalculateDto> fundDtoList = new ArrayList<>();
		
		
		List<MTL_AgreementFundMapping> agreementFundMapping = agreementFundMappingRepo.getByAgreement_Id(requestDto.getAgreementId());

	
		
		Double totalFund = 0.0;

		for (MTL_AgreementFundMapping fundMapping :
		        agreementFundMapping.stream()
		        .collect(Collectors.toMap(
		            x -> x.getFundType().getId(),
		            x -> x,
		            (existing, duplicate) -> existing
		        ))
		        .values()) {

		    Double fundAmount = 0.0;

		    FundCalculateDto fundDto = new FundCalculateDto();
		    fundDto.setFundTypeId(fundMapping.getFundType().getId());

		    if(requestDto.isAnnuityEdited()
		            && fundMapping.getFundType().isAnnuity()) {

		        fundAmount = requestDto.getAnnuity();

		    }
		    else {

		        fundAmount =
		                fundMapping.getHourlyRate() * totalHours;
		    }

		    fundDto.setFundName(
		            fundMapping.getFundType().getFundTypeName());

		    fundDto.setFundAmount(fundAmount);

		    totalFund += fundAmount;

		    fundDtoList.add(fundDto);
		}
		
		
		Double st = mapping.getHourlyRate() * requestDto.getStHours();
		Double ot = mapping.getHourlyRate() * 1.5 * requestDto.getOtHours() ;
		Double dt = mapping.getHourlyRate() * 2 * requestDto.getDtHours() ;	
		
		
		REResponseDto response = new REResponseDto();
		
		response.setGrossWages(st + ot + dt);
		response.setFundCalculatedList(fundDtoList);
		response.setTotalFund(totalFund);
		response.setAnnuityEdited(requestDto.isAnnuityEdited());

		
		return response;
	}


}
