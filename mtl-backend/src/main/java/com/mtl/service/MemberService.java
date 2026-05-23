package com.mtl.service;

import java.util.List;

import com.mtl.dto.MemberDto;
import com.mtl.entity.MTL_Member;

public interface MemberService {

	MTL_Member createMember(MemberDto member);

	MTL_Member getMemberById(Long id);

	List<MTL_Member> getAllMembers();

	MTL_Member validateSsn(String ssn);
}
