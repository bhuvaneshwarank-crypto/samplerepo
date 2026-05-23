package com.mtl.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mtl.dto.MemberDto;
import com.mtl.entity.MTL_Member;
import com.mtl.service.MemberService;
import com.mtl.utils.APIResponse;
import com.mtl.utils.Response;



@RestController
@RequestMapping("/api/v1")
public class MemberController {

	@Autowired
	private MemberService memberService;
	
	@GetMapping("/validate-ssn")
	public APIResponse<?> validateSsn(@RequestParam String ssn) {
		try {
			MTL_Member member = memberService.validateSsn(ssn);
			return Response.getSuccessResponse(member, "VALIDATED SUCCESSFULLY", HttpStatus.OK);
		} catch (Exception e) {
			return Response.getFailureResponse(e, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
	
	@PostMapping("/add-member")
	public APIResponse<?> createMember(@RequestBody MemberDto memberDto) {
		 System.out.println(memberDto.getEmail());
		try {
			MTL_Member member = memberService.createMember(memberDto);
			return Response.getSuccessResponse(member, "MEMBER CREATED SUCCESSFULLY", HttpStatus.OK);
		} catch (Exception e) {
			return Response.getFailureResponse(e, HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}
}
