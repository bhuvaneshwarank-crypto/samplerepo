package com.mtl.repository;

import com.mtl.entity.MTL_AgreementFundMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MTL_AgreementFundMappingRepository extends JpaRepository<MTL_AgreementFundMapping, Long> {
    List<MTL_AgreementFundMapping> findByAgreementIdAndIsActiveTrue(Long agreementId);

    @Query("SELECT m FROM MTL_AgreementFundMapping m " +
           "WHERE m.agreement.id = :agreementId " +
           "  AND m.isActive = true " +
           "  AND m.fundType.status = true " +
           "ORDER BY m.fundType.fundTypeCode")
    List<MTL_AgreementFundMapping> findActiveByAgreement(@Param("agreementId") Long agreementId);

    @Query("SELECT p FROM MTL_AgreementFundMapping p WHERE p.agreement.id = :agreementId")
	List<MTL_AgreementFundMapping> findAllById(Long agreementId);
}
