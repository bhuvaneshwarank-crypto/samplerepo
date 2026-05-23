package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FDFundInfo;

@Repository
public interface FDFundInfoRepository extends JpaRepository<MTL_FDFundInfo, Long> {

}
