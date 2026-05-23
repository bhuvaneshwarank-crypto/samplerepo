package org.example.lcma.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", uniqueConstraints = { @UniqueConstraint(columnNames = "Username"),
		@UniqueConstraint(columnNames = "ContactEmail") })
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "UserID")
	private Long userId;

	@Column(name = "TenantId", nullable = false)
	private Long tenantId;

	@Column(name = "EmployerId")
	private Long employerId;

	@Column(name = "FirstName", nullable = false, length = 100)
	private String firstName;

	@Column(name = "MiddleName", length = 100)
	private String middleName;

	@Column(name = "LastName", nullable = false, length = 100)
	private String lastName;

	@Column(name = "ContactEmail", length = 150)
	private String contactEmail;

	@Column(name = "ContactNumber", length = 20)
	private String contactNumber;

	@Column(name = "Username", unique = true, nullable = false, length = 100)
	private String username;

	@Column(name = "Password", nullable = false, length = 500)
	private String password;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdDate;

	@Column(name = "IsActive", nullable = false)
	private Boolean isActive = true;

	@Column(name = "LastLoginDate")
	private LocalDateTime lastLoginDate;

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	@Column(name = "account_non_locked", nullable = false)
	private Boolean accountNonLocked = true;

	@Column(name = "account_non_expired", nullable = false)
	private Boolean accountNonExpired = true;

	@Column(name = "credentials_non_expired", nullable = false)
	private Boolean credentialsNonExpired = true;

	private String resetToken;

	private java.util.Date resetTokenExpiry;

	// OTP stored as BCrypt hash (never plain text)
	private String otp;

	private LocalDateTime otpExpiry;

	// BUG-003: tracks failed OTP guesses to prevent brute-force
	@Column(name = "otp_failed_attempts", nullable = false)
	private Integer otpFailedAttempts = 0;

	@Column(name = "last_logout_at")
	private LocalDateTime lastLogoutAt;

	@Column(name = "failed_login_attempts", nullable = false)
	private Integer failedLoginAttempts = 0;

	@ManyToMany(fetch = FetchType.EAGER)
	@JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
	private Set<Role> roles = new HashSet<>();

	@PrePersist
	protected void onCreate() {
		createdDate = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
		if (isActive == null) isActive = true;
		if (accountNonLocked == null) accountNonLocked = true;
		if (accountNonExpired == null) accountNonExpired = true;
		if (credentialsNonExpired == null) credentialsNonExpired = true;
		if (failedLoginAttempts == null) failedLoginAttempts = 0;
		if (otpFailedAttempts == null) otpFailedAttempts = 0;
		if (createdDate == null) createdDate = LocalDateTime.now();
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	public User() {
	}

	public User(String username, String contactEmail, String password) {
		this.username = username;
		this.contactEmail = contactEmail;
		this.password = password;
	}

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public Long getTenantId() { return tenantId; }
	public void setTenantId(Long tenantId) { this.tenantId = tenantId; }

	public Long getEmployerId() { return employerId; }
	public void setEmployerId(Long employerId) { this.employerId = employerId; }

	public String getFirstName() { return firstName; }
	public void setFirstName(String firstName) { this.firstName = firstName; }

	public String getMiddleName() { return middleName; }
	public void setMiddleName(String middleName) { this.middleName = middleName; }

	public String getLastName() { return lastName; }
	public void setLastName(String lastName) { this.lastName = lastName; }

	public String getContactEmail() { return contactEmail; }
	public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

	public String getContactNumber() { return contactNumber; }
	public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }

	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public LocalDateTime getCreatedDate() { return createdDate; }
	public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

	public Boolean getIsActive() { return isActive; }
	public void setIsActive(Boolean isActive) { this.isActive = isActive; }

	public LocalDateTime getLastLoginDate() { return lastLoginDate; }
	public void setLastLoginDate(LocalDateTime lastLoginDate) { this.lastLoginDate = lastLoginDate; }

	public LocalDateTime getUpdatedAt() { return updatedAt; }
	public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

	public Set<Role> getRoles() { return roles; }
	public void setRoles(Set<Role> roles) { this.roles = roles; }

	public void addRole(Role role) {
		this.roles.add(role);
		role.getUsers().add(this);
	}

	public void removeRole(Role role) {
		this.roles.remove(role);
		role.getUsers().remove(this);
	}

	public String getResetToken() { return resetToken; }
	public void setResetToken(String resetToken) { this.resetToken = resetToken; }

	public java.util.Date getResetTokenExpiry() { return resetTokenExpiry; }
	public void setResetTokenExpiry(java.util.Date resetTokenExpiry) { this.resetTokenExpiry = resetTokenExpiry; }

	public String getOtp() { return otp; }
	public void setOtp(String otp) { this.otp = otp; }

	public LocalDateTime getOtpExpiry() { return otpExpiry; }
	public void setOtpExpiry(LocalDateTime otpExpiry) { this.otpExpiry = otpExpiry; }

	public Integer getOtpFailedAttempts() { return otpFailedAttempts; }
	public void setOtpFailedAttempts(Integer otpFailedAttempts) { this.otpFailedAttempts = otpFailedAttempts; }

	public LocalDateTime getLastLogoutAt() { return lastLogoutAt; }
	public void setLastLogoutAt(LocalDateTime lastLogoutAt) { this.lastLogoutAt = lastLogoutAt; }

	public Integer getFailedLoginAttempts() { return failedLoginAttempts; }
	public void setFailedLoginAttempts(Integer failedLoginAttempts) { this.failedLoginAttempts = failedLoginAttempts; }

	public Boolean getAccountNonLocked() { return accountNonLocked; }
	public void setAccountNonLocked(Boolean accountNonLocked) { this.accountNonLocked = accountNonLocked; }

	public Boolean getAccountNonExpired() { return accountNonExpired; }
	public void setAccountNonExpired(Boolean accountNonExpired) { this.accountNonExpired = accountNonExpired; }

	public Boolean getCredentialsNonExpired() { return credentialsNonExpired; }
	public void setCredentialsNonExpired(Boolean credentialsNonExpired) { this.credentialsNonExpired = credentialsNonExpired; }
}
