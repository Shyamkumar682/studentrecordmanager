package com.cwm.studentmanagement.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StudentDTO {
	
	private Long id;
	
	@NotBlank(message = "First name is required")
	private String firstName;
	
	private String lastName;
	
	@NotBlank(message = "Email is required")
	private String email;
	
	private String phoneNumber;
	
	@Size(max=500, message = "Address must be within 500 characters")
	private String address;
	
    private boolean active;

	private String portalPassword;

	private LocalDateTime createdAt;

	private Long marksId;

	private boolean addMarks;

	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer javaMarks;

	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer iiotMarks;

	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer sensingTechnologyMarks;

	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer digitalElectronicMarks;

	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer computerNetworkMarks;

	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer probabilityMarks;
	

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getFullName() {
		String first = firstName != null ? firstName.trim() : "";
		String last = lastName != null ? lastName.trim() : "";
		return last.isEmpty() ? first : first + " " + last;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public String getPortalPassword() {
		return portalPassword;
	}

	public void setPortalPassword(String portalPassword) {
		this.portalPassword = portalPassword;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public Long getMarksId() {
		return marksId;
	}

	public void setMarksId(Long marksId) {
		this.marksId = marksId;
	}

	public boolean isAddMarks() {
		return addMarks;
	}

	public void setAddMarks(boolean addMarks) {
		this.addMarks = addMarks;
	}

	public Integer getJavaMarks() {
		return javaMarks;
	}

	public void setJavaMarks(Integer javaMarks) {
		this.javaMarks = javaMarks;
	}

	public Integer getIiotMarks() {
		return iiotMarks;
	}

	public void setIiotMarks(Integer iiotMarks) {
		this.iiotMarks = iiotMarks;
	}

	public Integer getSensingTechnologyMarks() {
		return sensingTechnologyMarks;
	}

	public void setSensingTechnologyMarks(Integer sensingTechnologyMarks) {
		this.sensingTechnologyMarks = sensingTechnologyMarks;
	}

	public Integer getDigitalElectronicMarks() {
		return digitalElectronicMarks;
	}

	public void setDigitalElectronicMarks(Integer digitalElectronicMarks) {
		this.digitalElectronicMarks = digitalElectronicMarks;
	}

	public Integer getComputerNetworkMarks() {
		return computerNetworkMarks;
	}

	public void setComputerNetworkMarks(Integer computerNetworkMarks) {
		this.computerNetworkMarks = computerNetworkMarks;
	}

	public Integer getProbabilityMarks() {
		return probabilityMarks;
	}

	public void setProbabilityMarks(Integer probabilityMarks) {
		this.probabilityMarks = probabilityMarks;
	}

	public boolean hasAnyMarksInput() {
		return javaMarks != null || iiotMarks != null || sensingTechnologyMarks != null
				|| digitalElectronicMarks != null || computerNetworkMarks != null || probabilityMarks != null;
	}

	public boolean hasAllMarks() {
		return javaMarks != null && iiotMarks != null && sensingTechnologyMarks != null
				&& digitalElectronicMarks != null && computerNetworkMarks != null && probabilityMarks != null;
	}

}
