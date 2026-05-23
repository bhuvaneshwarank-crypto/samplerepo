package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FAHeaderStatus;

@Repository
public interface FAHeaderStatusRepository extends JpaRepository<MTL_FAHeaderStatus, Long> {

    Optional<MTL_FAHeaderStatus> findByMtlFAHeaderStatusCode(String code);

    Optional<MTL_FAHeaderStatus> findByMtlFAHeaderStatusName(String name);
}
