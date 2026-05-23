package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_FDByEmployer;

@Repository
public interface FDByEmployerRepository extends JpaRepository<MTL_FDByEmployer, Long> {

}
