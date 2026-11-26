package com.cwm.studentmanagement.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.dto.StudentMarksDTO;
import com.cwm.studentmanagement.service.StudentMarksService;
import com.cwm.studentmanagement.service.StudentService;

/**
 * Controller for the Student Login and Student Portal Dashboard.
 * Student IDs are registered exclusively by the Admin.
 */
@Controller
@RequestMapping("/student")
public class StudentPortalController {

	private final StudentService studentService;
	private final StudentMarksService marksService;

	public StudentPortalController(StudentService studentService, StudentMarksService marksService) {
		this.studentService = studentService;
		this.marksService = marksService;
	}

	@GetMapping("/login")
	public String studentLogin(Authentication authentication) {
		if (isStudentAuthenticated(authentication)) {
			return "redirect:/student/dashboard";
		}
		return "student-login";
	}

	@GetMapping("/dashboard")
	public String studentDashboard(Authentication authentication, Model model) {
		StudentDTO student = studentService.getStudentByEmail(authentication.getName());
		List<CourseDTO> courses = studentService.getEnrolledCoursesByStudentId(student.getId());
		BigDecimal totalFee = courses.stream()
				.map(CourseDTO::getFee)
				.filter(Objects::nonNull)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		StudentMarksDTO marks = marksService.getMarksByStudentId(student.getId()).orElse(null);

		model.addAttribute("student", student);
		model.addAttribute("courses", courses);
		model.addAttribute("totalFee", totalFee);
		model.addAttribute("marks", marks);
		return "student-portal";
	}

	@GetMapping("/record/download")
	public ResponseEntity<byte[]> downloadMyRecord(Authentication authentication) {
		StudentDTO student = studentService.getStudentByEmail(authentication.getName());
		byte[] csvBytes = studentService.exportStudentRecordCsv(student.getId());
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION,
						"attachment; filename=\"student-" + student.getId() + "-record.csv\"")
				.contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
				.body(csvBytes);
	}

	private boolean isStudentAuthenticated(Authentication authentication) {
		if (authentication == null
				|| !authentication.isAuthenticated()
				|| authentication instanceof AnonymousAuthenticationToken) {
			return false;
		}
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_STUDENT".equals(authority.getAuthority()));
	}
}
