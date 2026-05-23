package com.mtl.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_CustomerEmployerAgreementMapping;

@Repository
public interface MTL_CustomerEmployerAgreementMappingRepo extends JpaRepository<MTL_CustomerEmployerAgreementMapping, Long>{

	@Query("SELECT ag FROM MTL_CustomerEmployerAgreementMapping ag WHERE ag.customer.id= :customerId AND ag.employer.id= :employerId AND ag.agreement.id= :agreementId")
	MTL_CustomerEmployerAgreementMapping findByCustomerIdAndEmployerIdAndAgreementId(Long customerId, Long employerId,
			Long agreementId);

}
