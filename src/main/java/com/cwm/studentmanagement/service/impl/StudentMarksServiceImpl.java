package com.cwm.studentmanagement.service.impl;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.cwm.studentmanagement.dto.StudentMarksDTO;
import com.cwm.studentmanagement.model.StudentMarks;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.repository.StudentMarksRepository;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.service.StudentMarksService;

/**
 * Service implementation for creating, updating, and reading student marks.
 */
@Service
@Transactional
public class StudentMarksServiceImpl implements StudentMarksService {

	private final StudentMarksRepository marksRepository;
	private final StudentRepository studentRepository;

	public StudentMarksServiceImpl(StudentMarksRepository marksRepository,
			StudentRepository studentRepository) {
		this.marksRepository = marksRepository;
		this.studentRepository = studentRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<StudentMarksDTO> getMarksList(int page, int size) {
		return getMarksList(page, size, null);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<StudentMarksDTO> getMarksList(int page, int size, String keyword) {
		PageRequest pageRequest = PageRequest.of(page, size);
		Page<StudentMarks> result = StringUtils.hasText(keyword)
				? marksRepository.searchMarks(keyword.trim(), pageRequest)
				: marksRepository.findAllByOrderByIdDesc(pageRequest);
		return result.map(this::toDto);
	}

	@Override
	@Transactional(readOnly = true)
	public StudentMarksDTO getMarksById(Long id) {
		StudentMarks entity = marksRepository.findWithStudentById(id)
				.orElseThrow(() -> new RuntimeException("Marks record not found"));
		return toDto(entity);
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<StudentMarksDTO> getMarksByStudentId(Long studentId) {
		return marksRepository.findByStudentId(studentId).map(this::toDto);
	}

	@Override
	public StudentMarksDTO saveOrUpdateMarks(StudentMarksDTO dto) {
		Students student = studentRepository.findById(dto.getStudentId())
				.orElseThrow(() -> new RuntimeException("Student not found"));

		// Reuse existing record if marks were already entered for this student
		StudentMarks entity = marksRepository.findByStudentId(dto.getStudentId())
				.orElseGet(StudentMarks::new);
		entity.setStudent(student);
		return applyAndSave(entity, dto);
	}

	@Override
	public StudentMarksDTO updateMarks(Long id, StudentMarksDTO dto) {
		StudentMarks entity = marksRepository.findWithStudentById(id)
				.orElseThrow(() -> new RuntimeException("Marks record not found"));
		return applyAndSave(entity, dto);
	}

	@Override
	public void deleteMarks(Long id) {
		StudentMarks entity = marksRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Marks record not found"));
		marksRepository.delete(entity);
	}

	private StudentMarksDTO applyAndSave(StudentMarks entity, StudentMarksDTO dto) {
		entity.setJavaMarks(dto.getJavaMarks());
		entity.setIiotMarks(dto.getIiotMarks());
		entity.setSensingTechnologyMarks(dto.getSensingTechnologyMarks());
		entity.setDigitalElectronicMarks(dto.getDigitalElectronicMarks());
		entity.setComputerNetworkMarks(dto.getComputerNetworkMarks());
		entity.setProbabilityMarks(dto.getProbabilityMarks());
		return toDto(marksRepository.save(entity));
	}

	private StudentMarksDTO toDto(StudentMarks entity) {
		StudentMarksDTO dto = new StudentMarksDTO();
		dto.setId(entity.getId());
		Students student = entity.getStudent();
		dto.setStudentId(student.getId());
		dto.setStudentName(student.getFullName());
		dto.setStudentEmail(student.getEmail());
		dto.setJavaMarks(entity.getJavaMarks());
		dto.setIiotMarks(entity.getIiotMarks());
		dto.setSensingTechnologyMarks(entity.getSensingTechnologyMarks());
		dto.setDigitalElectronicMarks(entity.getDigitalElectronicMarks());
		dto.setComputerNetworkMarks(entity.getComputerNetworkMarks());
		dto.setProbabilityMarks(entity.getProbabilityMarks());
		return dto;
	}
}
