package com.cwm.studentmanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class StudentMarksDTO {

	private Long id;

	@NotNull(message = "Student is required")
	private Long studentId;

	private String studentName;
	private String studentEmail;

	@NotNull(message = "Java marks are required")
	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer javaMarks;

	@NotNull(message = "IIOT marks are required")
	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer iiotMarks;

	@NotNull(message = "Sensing Technology marks are required")
	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer sensingTechnologyMarks;

	@NotNull(message = "Digital Electronic marks are required")
	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer digitalElectronicMarks;

	@NotNull(message = "Computer Network marks are required")
	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer computerNetworkMarks;

	@NotNull(message = "Probability marks are required")
	@Min(value = 0, message = "Marks must be between 0 and 100")
	@Max(value = 100, message = "Marks must be between 0 and 100")
	private Integer probabilityMarks;

	public int getTotalMarks() {
		return safe(javaMarks) + safe(iiotMarks) + safe(sensingTechnologyMarks)
				+ safe(digitalElectronicMarks) + safe(computerNetworkMarks) + safe(probabilityMarks);
	}

	public double getPercentage() {
		return Math.round((getTotalMarks() / 6.0) * 100.0) / 100.0;
	}

	public String getGrade() {
		double pct = getPercentage();
		if (pct >= 90)
			return "A+";
		if (pct >= 80)
			return "A";
		if (pct >= 70)
			return "B";
		if (pct >= 60)
			return "C";
		if (pct >= 50)
			return "D";
		return "F";
	}

	private int safe(Integer value) {
		return value != null ? value : 0;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getStudentId() {
		return studentId;
	}

	public void setStudentId(Long studentId) {
		this.studentId = studentId;
	}

	public String getStudentName() {
		return studentName;
	}

	public void setStudentName(String studentName) {
		this.studentName = studentName;
	}

	public String getStudentEmail() {
		return studentEmail;
	}

	public void setStudentEmail(String studentEmail) {
		this.studentEmail = studentEmail;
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
}
