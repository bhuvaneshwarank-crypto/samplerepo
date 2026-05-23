package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_Agreement;

@Repository
public interface MTL_AgreementRepository extends JpaRepository<MTL_Agreement, Long> {

}