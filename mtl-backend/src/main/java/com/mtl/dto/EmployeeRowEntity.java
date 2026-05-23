package com.mtl.dto;

public class EmployeeRowEntity {
	private String no;
	private String ssn;
	private String lastName;
	private String firstName;
	private String mi;
	private String hourClass;
	private String jobClass;
	private String hours;
	private String otHours;
	private String dtHours;
	private String amount;

	// Constructor
	public EmployeeRowEntity(String no, String ssn, String lastName, String firstName, String mi,String hourClass,
			String jobClass, String hours, String otHours, String dtHours, String amount) {
		this.no = no;
		this.ssn=ssn;
		this.lastName = lastName;
		this.firstName = firstName;
		this.mi = mi;
		this.hourClass=hourClass;
		this.jobClass = jobClass;
		this.hours = hours;
		this.otHours = otHours;
		this.dtHours = dtHours;
		this.amount = amount;
	}

	// Getters (JasperReports uses these to fetch values)
	public String getNo() {
        return this.no;
    }

    // Setter (if needed)
    public void setNo(String no) {
        this.no = no;
    }
	public String getSsn() {
		return ssn;
	}

	public void setSsn(String ssn) {
		this.ssn = ssn;
	}

	public String getLastName() {
		return lastName;
	}

	public String getFirstName() {
		return firstName;
	}

	public String getMi() {
		return mi;
	}
	public String getJobClass() {
		return jobClass;
	}

	public String getHours() {
		return hours;
	}

	public String getOtHours() {
		return otHours;
	}

	public String getDtHours() {
		return dtHours;
	}

	public String getAmount() {
		return amount;
	}

	public void setAmount(String amount) {
		this.amount = amount;
	}

	public String getHourClass() {
		return hourClass;
	}

	public void setHourClass(String hourClass) {
		this.hourClass = hourClass;
	}
	
}