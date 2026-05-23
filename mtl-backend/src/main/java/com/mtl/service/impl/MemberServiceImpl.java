package com.mtl.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.mtl.dto.MemberDto;
import com.mtl.entity.MTL_Address;
import com.mtl.entity.MTL_Member;
import com.mtl.enumeration.EntityType;
import com.mtl.repository.AddressRepository;
import com.mtl.repository.MemberRepository;
import com.mtl.service.MemberService;

@Service
public class MemberServiceImpl implements MemberService {

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private AddressRepository addressRepository;

	@Override
	public MTL_Member createMember(MemberDto memberDto) {
		if (memberRepository.existsBySsn(memberDto.getSsn())) {
			throw new RuntimeException("SSN already exists");
		}

		MTL_Member newMember = new MTL_Member();
		newMember.setTenant(memberDto.getTenant());
		newMember.setSsn(memberDto.getSsn());
		newMember.setFirstName(memberDto.getFirstName());
		newMember.setLastName(memberDto.getLastName());
		newMember.setMiddleName(memberDto.getInitial());
		newMember.setPrimaryEmail(memberDto.getEmail());
		newMember.setContactNumber(memberDto.getContactNumber());
		newMember.setActive(true);

		MTL_Member savedMember = memberRepository.save(newMember);

		if (memberDto.getAddress() != null) {
			MTL_Address address;
			if (memberDto.getAddress().getId() == null) {
				address = new MTL_Address();
				address.setAddressLine_1(memberDto.getAddress().getAddress());
				address.setCity(memberDto.getAddress().getCity());
				address.setState(memberDto.getAddress().getStateCode());
				address.setCountry(memberDto.getAddress().getCountry());
				address.setZipcode(memberDto.getAddress().getZipCode());
				address.setEntityType(EntityType.MEMBER.name());
				address.setEntityId(savedMember.getId());
				address.setTenant(memberDto.getTenant());
				addressRepository.save(address);
			} else {
				address = addressRepository.findById(memberDto.getAddress().getId())
						.orElseThrow(() -> new RuntimeException("Address not found"));
				address.setEntityId(savedMember.getId());
				address.setEntityType(EntityType.MEMBER.name());
				addressRepository.save(address);
			}
		}

		return savedMember;
	}

	@Override
	public MTL_Member getMemberById(Long id) {
		return memberRepository.findById(id).orElseThrow(() -> new RuntimeException("Member not found with id: " + id));
	}

	@Override
	public List<MTL_Member> getAllMembers() {
		return memberRepository.findAll();
	}

	@Override
	public MTL_Member validateSsn(String ssn) {
		return memberRepository.findBySsn(ssn)
				.orElseThrow(() -> new RuntimeException("SSN " + ssn + " not found"));
	}
}
