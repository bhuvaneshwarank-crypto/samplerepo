package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAFinancialProcessStatus;

@Repository
public interface FAFinancialProcessStatusRepository extends JpaRepository<MTL_FAFinancialProcessStatus, Long> {

    Optional<MTL_FAFinancialProcessStatus> findByFinancialProcessStatusCode(String code);

    Optional<MTL_FAFinancialProcessStatus> findByFinancialProcessStatusName(String name);
}
