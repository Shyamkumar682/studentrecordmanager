package com.cwm.studentmanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cwm.studentmanagement.dto.EnrollmentDTO;
import com.cwm.studentmanagement.dto.EnrollmentSummaryDTO;
import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.service.CourseService;
import com.cwm.studentmanagement.service.EnrollmentService;
import com.cwm.studentmanagement.service.StudentMarksService;
import com.cwm.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/enrollments")
public class EnrollmentController {
	
	private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);
	
	private final CourseService courseService;
	private final StudentService studentService;
	private final EnrollmentService enrollmentService;
	private final StudentMarksService marksService;
	
	public EnrollmentController(CourseService courseService,
			StudentService studentService,
			EnrollmentService enrollmentService,
			StudentMarksService marksService) {
		this.courseService = courseService;
		this.studentService = studentService;
		this.enrollmentService = enrollmentService;
		this.marksService = marksService;
	}
	
	@GetMapping("/showEnroll")
	public String showEnroll(Model model) {
		log.info("Get /enrollments/showEnroll - showing enrollment page.");
		
		model.addAttribute("enrollmentDto", new EnrollmentDTO());
		model.addAttribute("courseList", courseService.getAllCourses());
		model.addAttribute("studentList", studentService.getAllStudents());
		return "enroll-course";
	}
	
	
	@GetMapping("/enrollmentList")
	public String enrollmentList(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(value = "keyword", required = false) String keyword,
			Model model,
			@RequestParam(value="message", required = false) String message) 
	{
		log.info("Get /enrollmentList - showing enrolled student list page");
		
		Page<EnrollmentSummaryDTO> students = enrollmentService.getEnrolledStudents(page, size, keyword);
		model.addAttribute("students", students);
		model.addAttribute("keyword", keyword);
		model.addAttribute("message", message);
		
		return "enrolled-students";
	}
	
	
	@PostMapping("/enrollCourse")
	public String enrollCourse(@Valid @ModelAttribute("enrollmentDto") EnrollmentDTO enrollmentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		
		log.info("Post /enrollments/enrollCourse - enrollment request received.");

		if(bindingResult.hasErrors()) {
			model.addAttribute("courseList", courseService.getAllCourses());
			model.addAttribute("studentList", studentService.getAllStudents());
			return "enroll-course";
		}
		
		enrollmentService.enrollStudentToCourses(enrollmentDTO);
		redirectAttributes.addAttribute("message", "Enrollment successfully!!");
		
		log.info("Post /enrollments/enrollCourse - Enrollment successfully.");
		
		return "redirect:/enrollments/enrollmentList";
	
	}
	
	@GetMapping("/getStudentEnrollmentDetails/{id}")
	public String getStudentEnrollmentDetails(@PathVariable Long id, Model model,
			@RequestParam(defaultValue = "enrollments") String source) {
		
		EnrollmentSummaryDTO enrollmentSummaryDTO 
					= enrollmentService.findEnrolledStudentCourseDetails(id);
		
		model.addAttribute("enrollmentSummaryDTO", enrollmentSummaryDTO);
		model.addAttribute("source", source);
		model.addAttribute("marks", marksService.getMarksByStudentId(id).orElse(null));
		
		return "enrollment-details";
		
	}

	@PostMapping("/{studentId}/delete")
	public String deleteStudentEnrollments(@PathVariable Long studentId, RedirectAttributes redirectAttributes) {
		enrollmentService.deleteEnrollmentsByStudentId(studentId);
		redirectAttributes.addAttribute("message", "Enrollment removed successfully!!");
		return "redirect:/enrollments/enrollmentList";
	}
	
	
	
	
	
	
	
	

}
