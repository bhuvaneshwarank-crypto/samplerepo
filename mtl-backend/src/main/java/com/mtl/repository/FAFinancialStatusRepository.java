package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAFinancialStatus;

@Repository
public interface FAFinancialStatusRepository extends JpaRepository<MTL_FAFinancialStatus, Long> {

    Optional<MTL_FAFinancialStatus> findByFinancialProcessStatusCode(String code);

    Optional<MTL_FAFinancialStatus> findByFinancialProcessStatusName(String name);
}
