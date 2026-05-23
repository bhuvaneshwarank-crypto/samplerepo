package com.mtl.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAFinancial;

@Repository
public interface FAFinancialRepository extends JpaRepository<MTL_FAFinancial, Long> {

	@Query("SELECT f FROM MTL_FAFinancial f WHERE f.faHeader.id = :headerId ORDER BY f.createdOn DESC")
	List<MTL_FAFinancial> findByHeaderIdOrderByCreatedAtDesc(@Param("headerId") Long headerId);

    Optional<MTL_FAFinancial> findByFaHeader_IdAndRecordStatus(Long faHeaderId, String status);

    List<MTL_FAFinancial> findByRecordStatus(String status);

    List<MTL_FAFinancial> findByFaHeader_Id(Long faHeaderId);
}
