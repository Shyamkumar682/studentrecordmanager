package com.cwm.studentmanagement.service;

import java.util.Optional;

import org.springframework.data.domain.Page;

import com.cwm.studentmanagement.dto.StudentMarksDTO;

/**
 * Service interface for managing student subject marks.
 */
public interface StudentMarksService {

	Page<StudentMarksDTO> getMarksList(int page, int size);

	Page<StudentMarksDTO> getMarksList(int page, int size, String keyword);

	StudentMarksDTO getMarksById(Long id);

	Optional<StudentMarksDTO> getMarksByStudentId(Long studentId);

	StudentMarksDTO saveOrUpdateMarks(StudentMarksDTO dto);

	StudentMarksDTO updateMarks(Long id, StudentMarksDTO dto);

	void deleteMarks(Long id);
}
