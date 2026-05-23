package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_AgreementJobClassMapping;



@Repository
public interface AgreementJobClassMappingRepository extends JpaRepository<MTL_AgreementJobClassMapping, Long>{

	List<MTL_AgreementJobClassMapping> getByAgreementId(Long agreementId);
	
}
