package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_Agreement_Mapping;


@Repository
public interface MTL_Agreement_MappingRepository extends JpaRepository<MTL_Agreement_Mapping, Long>{

}
