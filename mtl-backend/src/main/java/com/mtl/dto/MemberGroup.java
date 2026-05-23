package com.mtl.dto;

import java.util.List;

public class MemberGroup {
	private Long memberId;
	private List<JobClassGroup> jobClassGroups;

	public MemberGroup() {
	}

	public MemberGroup(Long memberId, List<JobClassGroup> jcgs) {
		this.memberId = memberId;
		this.jobClassGroups = jcgs;
	}

	public Long getMemberId() {
		return memberId;
	}

	public List<JobClassGroup> getJobClassGroups() {
		return jobClassGroups;
	}

	public void setMemberId(Long v) {
		memberId = v;
	}

	public void setJobClassGroups(List<JobClassGroup> v) {
		jobClassGroups = v;
	}

}
