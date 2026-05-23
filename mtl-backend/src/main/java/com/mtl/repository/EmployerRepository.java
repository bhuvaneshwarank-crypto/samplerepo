package com.mtl.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mtl.entity.MTL_Employer;

public interface EmployerRepository
        extends JpaRepository<MTL_Employer, Long> {

}
