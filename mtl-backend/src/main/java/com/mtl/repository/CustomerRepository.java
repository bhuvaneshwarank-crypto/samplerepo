package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_Customer;

@Repository
public interface CustomerRepository extends JpaRepository<MTL_Customer, Long> {

    @Query("""
        SELECT c.customerName
        FROM MTL_Customer c
        WHERE c.id = :customerId
        AND c.status = true
    """)
    Optional<String> getCustomerName(@Param("customerId") Long customerId);
}
