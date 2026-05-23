package com.mtl.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mtl_member_job_class_maping")
public class MTL_MemberJobClassMapping {

	@Id
	private Long id;
	
	@ManyToOne
	@JoinColumn(name = "member_id")
	private MTL_Member member; 
	
	@ManyToOne
	@JoinColumn(name = "jobclass_id")
	private MTL_JobClass jobClass;
	
	private boolean isActive;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public MTL_Member getMember() {
		return member;
	}

	public void setMember(MTL_Member member) {
		this.member = member;
	}

	public MTL_JobClass getJobClass() {
		return jobClass;
	}

	public void setJobClass(MTL_JobClass jobClass) {
		this.jobClass = jobClass;
	}

	public boolean isActive() {
		return isActive;
	}

	public void setActive(boolean isActive) {
		this.isActive = isActive;
	}
	
	
}
