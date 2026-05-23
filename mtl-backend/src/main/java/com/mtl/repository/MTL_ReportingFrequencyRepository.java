package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_ReportingFrequency;

@Repository
public interface MTL_ReportingFrequencyRepository extends JpaRepository<MTL_ReportingFrequency, Long>{

}
