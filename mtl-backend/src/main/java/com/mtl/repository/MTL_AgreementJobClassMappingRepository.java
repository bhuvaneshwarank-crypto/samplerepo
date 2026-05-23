package com.mtl.repository;

import com.mtl.entity.MTL_AgreementJobClassMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MTL_AgreementJobClassMappingRepository extends JpaRepository<MTL_AgreementJobClassMapping,Long> {
    List<MTL_AgreementJobClassMapping> findByAgreementIdAndStatusTrue(Long id);
}
