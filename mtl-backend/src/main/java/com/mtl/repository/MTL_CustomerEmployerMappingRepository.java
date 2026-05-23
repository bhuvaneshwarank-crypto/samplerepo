package com.mtl.repository;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_CustomerEmployerMapping;


@Repository
public interface MTL_CustomerEmployerMappingRepository extends JpaRepository<MTL_CustomerEmployerMapping, Long>{

}
