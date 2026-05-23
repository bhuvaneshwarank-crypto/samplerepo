package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAHeaderProcessStatus;

@Repository
public interface FAHeaderProcessStatusRepository extends JpaRepository<MTL_FAHeaderProcessStatus, Long> {

    Optional<MTL_FAHeaderProcessStatus> findByMtlFAHeaderProcessStatusCode(String code);

    Optional<MTL_FAHeaderProcessStatus> findByMtlFAHeaderProcessStatusName(String name);
}
