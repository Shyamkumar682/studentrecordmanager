package com.cwm.studentmanagement.service;

import java.util.List;

import org.springframework.data.domain.Page;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.dto.StudentDTO;

public interface StudentService {
	
	boolean existsByEmailIgnoreCase(String email);
	
	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

	boolean isLoginUsernameTaken(String email, Long excludeStudentId);

	StudentDTO createStudent(StudentDTO studentDTO);
	
	Page<StudentDTO> getStudents(int page, int size);

	Page<StudentDTO> getStudents(int page, int size, String keyword);
	
	StudentDTO getStudentById(Long id);

	StudentDTO getStudentByEmail(String email);

	List<CourseDTO> getEnrolledCoursesByStudentId(Long studentId);
	
	StudentDTO updateStudent(Long id, StudentDTO studentDTO);

	StudentDTO resetPortalPassword(Long id);

	void ensurePortalAccountsForExistingStudents();

	void deleteStudent(Long id);

	byte[] exportStudentRecordCsv(Long id);
	
	List<StudentDTO> getAllStudents();

}
