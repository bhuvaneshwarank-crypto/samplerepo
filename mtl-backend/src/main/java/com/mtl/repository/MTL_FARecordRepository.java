package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FARecord;

@Repository
public interface MTL_FARecordRepository extends JpaRepository<MTL_FARecord, Long> {

	@Query("SELECT r FROM MTL_FARecord r " + "WHERE r.faHeader.id = :headerId "
			+ "ORDER BY r.mtlMemberId ASC, r.mtlFundTypeJobClassId ASC")
	List<MTL_FARecord> findByHeaderIdOrdered(@Param("headerId") Long headerId);

	@Query("SELECT r FROM MTL_FARecord r WHERE r.faHeader.id = :id")
	List<MTL_FARecord> findAllById(Long id);

}