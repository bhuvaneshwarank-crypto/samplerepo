package com.mtl.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FARecord;

@Repository
public interface FARecordRepository extends JpaRepository<MTL_FARecord, Long> {

    List<MTL_FARecord> findByFaHeader_Id(Long faHeaderId);

    List<MTL_FARecord> findByFaHeader_IdAndMtlStatus(Long faHeaderId, String status);

    void deleteByFaHeader_Id(Long faHeaderId);
}
