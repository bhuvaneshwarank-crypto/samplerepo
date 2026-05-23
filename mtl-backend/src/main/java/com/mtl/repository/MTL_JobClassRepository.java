package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_JobClass;

@Repository
public interface MTL_JobClassRepository extends JpaRepository<MTL_JobClass, Long> {

}
