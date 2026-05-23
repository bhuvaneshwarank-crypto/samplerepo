package com.mtl.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAHeader;

@Repository
public interface MTL_FAHeaderRepository extends JpaRepository<MTL_FAHeader, Long> {

    List<MTL_FAHeader> findByEmployerIdAndCustomerIdAndAgreementId(
            Long employerId, Long customerId, Long agreementId);

    @Query("SELECT h FROM MTL_FAHeader h WHERE h.id = :headerId")
    Optional<MTL_FAHeader> findByIdWithDetails(@Param("headerId") Long headerId);

}
