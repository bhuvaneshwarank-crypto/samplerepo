package com.mtl.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mtl.entity.MTL_Member;

@Repository
public interface MemberRepository extends JpaRepository<MTL_Member, Long> {

	boolean existsBySsn(String ssn);

	Optional<MTL_Member> findBySsn(String ssn);

}
