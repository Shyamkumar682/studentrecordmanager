package com.cwm.studentmanagement.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * Stores subject-wise marks for a student across the six core subjects.
 */
@Entity
@Table(name = "student_marks")
public class StudentMarks {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "student_id", nullable = false, unique = true)
	private Students student;

	@Column(nullable = false)
	private Integer javaMarks;

	@Column(nullable = false)
	private Integer iiotMarks;

	@Column(nullable = false)
	private Integer sensingTechnologyMarks;

	@Column(nullable = false)
	private Integer digitalElectronicMarks;

	@Column(nullable = false)
	private Integer computerNetworkMarks;

	@Column(nullable = false)
	private Integer probabilityMarks;

	@Column(nullable = false)
	private LocalDateTime updatedAt;

	@PrePersist
	@PreUpdate
	public void onSave() {
		updatedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Students getStudent() {
		return student;
	}

	public void setStudent(Students student) {
		this.student = student;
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

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}
}
