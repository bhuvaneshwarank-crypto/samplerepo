package org.example.lcma.repository;

import org.example.lcma.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByContactEmail(String contactEmail);
    
    Boolean existsByUsername(String username);
    
    Boolean existsByContactEmail(String contactEmail);
}

