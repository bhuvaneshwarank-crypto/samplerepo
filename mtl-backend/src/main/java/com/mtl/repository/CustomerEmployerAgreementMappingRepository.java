package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_CustomerEmployerAgreementMapping;

@Repository
public interface CustomerEmployerAgreementMappingRepository extends JpaRepository<MTL_CustomerEmployerAgreementMapping, Long> {

    @Query("""
        SELECT mapping
        FROM MTL_CustomerEmployerAgreementMapping mapping
        WHERE mapping.employer.id = :employerId
        AND mapping.customer.id = :customerId
        AND mapping.isActive = true
        """)
    List<MTL_CustomerEmployerAgreementMapping> findByEmployerIdAndCustomerCustomerIdAndStatusIsTrue(
            @Param("employerId") Long employerId,
            @Param("customerId") Long customerId);
}
