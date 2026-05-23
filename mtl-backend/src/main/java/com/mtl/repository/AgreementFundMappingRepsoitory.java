package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_AgreementFundMapping;


@Repository
public interface AgreementFundMappingRepsoitory extends JpaRepository<MTL_AgreementFundMapping, Long>{

	List<MTL_AgreementFundMapping> getByAgreement_Id(Long agreementId);
	
}
