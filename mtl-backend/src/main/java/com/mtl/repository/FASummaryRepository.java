package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FASummary;

@Repository
public interface FASummaryRepository extends JpaRepository<MTL_FASummary, Long> {

}
