package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FDByRulesEngine;

@Repository
public interface FDByRulesEngineRepository extends JpaRepository<MTL_FDByRulesEngine, Long> {

}
