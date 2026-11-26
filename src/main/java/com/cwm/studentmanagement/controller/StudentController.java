package com.cwm.studentmanagement.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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
import com.cwm.studentmanagement.config.ModelMapperConfig;
import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.service.StudentMarksService;
import com.cwm.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/students")
public class StudentController {

	private final ModelMapperConfig modelMapperConfig;

	private static final Logger log = LoggerFactory.getLogger(StudentController.class);

	private final StudentService studentService;
	private final StudentMarksService marksService;

	public StudentController(StudentService studentService,
			ModelMapperConfig modelMapperConfig,
			StudentMarksService marksService) {
		this.studentService = studentService;
		this.modelMapperConfig = modelMapperConfig;
		this.marksService = marksService;
	}

	@GetMapping("/new")
	public String showCreateStudent(Model model) {
		log.info("Get /new - showing create student page");

		model.addAttribute("studentDto", new StudentDTO());
		return "add-student";
	}

	@GetMapping("/list")
	public String listStudent(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(value = "keyword", required = false) String keyword,
			Model model,
			@RequestParam(value = "message", required = false) String message) {
		log.info("Get /list - showing list student page");

		Page<StudentDTO> students = studentService.getStudents(page, size, keyword);
		model.addAttribute("students", students);
		model.addAttribute("keyword", keyword);
		model.addAttribute("message", message);

		return "students";
	}

	@PostMapping("/save")
	public String createStudent(@Valid @ModelAttribute("studentDto") StudentDTO studentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {

		log.info("Post /save - create student request received");

		validateOptionalMarks(studentDTO, bindingResult);

		if (bindingResult.hasErrors()) {
			return "add-student";
		}

		if (studentService.existsByEmailIgnoreCase(studentDTO.getEmail())
				|| studentService.isLoginUsernameTaken(studentDTO.getEmail(), null)) {
			log.error("Post /save - email must be unique.");

			bindingResult.rejectValue("email", null, "email must be unique");

			return "add-student";
		}

		studentService.createStudent(studentDTO);
		redirectAttributes.addAttribute("message", "Student is added successfully!!");

		return "redirect:/students/list";

	}

	@GetMapping("/{id}")
	public String getStudentById(@PathVariable Long id,
			@RequestParam(value = "message", required = false) String message,
			Model model) {
		StudentDTO student = studentService.getStudentById(id);
		model.addAttribute("student", student);
		model.addAttribute("marks", marksService.getMarksByStudentId(id).orElse(null));
		model.addAttribute("message", message);

		return "view-student";

	}

	@GetMapping("/{id}/edit")
	public String editStudent(@PathVariable Long id, Model model) {
		StudentDTO student = studentService.getStudentById(id);
		model.addAttribute("studentDto", student);

		return "edit-student";

	}

	@PostMapping("/{id}/update")
	public String updateStudent(@PathVariable Long id,
			@Valid @ModelAttribute("studentDto") StudentDTO studentDTO,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {

		log.info("Post /update - update student request received");

		if (bindingResult.hasErrors()) {
			return "edit-student";
		}

		if (studentService.existsByEmailIgnoreCaseAndIdNot(studentDTO.getEmail(), id)
				|| studentService.isLoginUsernameTaken(studentDTO.getEmail(), id)) {
			log.error("Post /update - email must be unique.");

			bindingResult.rejectValue("email", null, "email must be unique");

			return "edit-student";
		}

		studentService.updateStudent(id, studentDTO);
		redirectAttributes.addAttribute("message", "Student is updated successfully!!");

		return "redirect:/students/list";

	}

	@GetMapping("/{id}/download")
	public ResponseEntity<byte[]> downloadStudentRecord(@PathVariable Long id) {
		log.info("Get /students/{}/download - exporting student record CSV", id);
		byte[] csvBytes = studentService.exportStudentRecordCsv(id);
		return ResponseEntity.ok()
				.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"student-" + id + "-record.csv\"")
				.contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
				.body(csvBytes);
	}

	@PostMapping("/{id}/reset-password")
	public String resetStudentPortalPassword(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		StudentDTO updated = studentService.resetPortalPassword(id);
		redirectAttributes.addAttribute("message",
				"Portal password reset to '" + updated.getPortalPassword() + "' (First 4 letters + Serial No).");
		return "redirect:/students/" + id;
	}

	@PostMapping("/{id}/delete")
	public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		log.info("Post /{id}/delete - delete student request received. {}", id);
		studentService.deleteStudent(id);
		redirectAttributes.addAttribute("message", "Student deleted successfully!!");
		return "redirect:/students/list";
	}

	private void validateOptionalMarks(StudentDTO dto, BindingResult bindingResult) {
		if (!dto.hasAnyMarksInput()) {
			return;
		}
		if (dto.getJavaMarks() == null) {
			bindingResult.rejectValue("javaMarks", null, "Java marks are required when adding marks");
		}
		if (dto.getIiotMarks() == null) {
			bindingResult.rejectValue("iiotMarks", null, "IIOT marks are required when adding marks");
		}
		if (dto.getSensingTechnologyMarks() == null) {
			bindingResult.rejectValue("sensingTechnologyMarks", null,
					"Sensing Technology marks are required when adding marks");
		}
		if (dto.getDigitalElectronicMarks() == null) {
			bindingResult.rejectValue("digitalElectronicMarks", null,
					"Digital Electronic marks are required when adding marks");
		}
		if (dto.getComputerNetworkMarks() == null) {
			bindingResult.rejectValue("computerNetworkMarks", null,
					"Computer Network marks are required when adding marks");
		}
		if (dto.getProbabilityMarks() == null) {
			bindingResult.rejectValue("probabilityMarks", null,
					"Probability marks are required when adding marks");
		}
	}

}
