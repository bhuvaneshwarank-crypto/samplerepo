package com.mtl.repository;

import com.mtl.entity.MTL_FundType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MTL_FundTypeRepository extends JpaRepository<MTL_FundType, Long> {
}
