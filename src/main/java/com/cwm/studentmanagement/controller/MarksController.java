package com.cwm.studentmanagement.controller;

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

import com.cwm.studentmanagement.dto.StudentMarksDTO;
import com.cwm.studentmanagement.service.StudentMarksService;
import com.cwm.studentmanagement.service.StudentService;

import jakarta.validation.Valid;

/**
 * Controller handling student marks creation, listing, viewing, and editing.
 */
@Controller
@RequestMapping("/marks")
public class MarksController {

	private final StudentMarksService marksService;
	private final StudentService studentService;

	public MarksController(StudentMarksService marksService, StudentService studentService) {
		this.marksService = marksService;
		this.studentService = studentService;
	}

	@GetMapping("/list")
	public String listMarks(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(value = "keyword", required = false) String keyword,
			Model model,
			@RequestParam(value = "message", required = false) String message) {
		Page<StudentMarksDTO> marksPage = marksService.getMarksList(page, size, keyword);
		model.addAttribute("marksPage", marksPage);
		model.addAttribute("keyword", keyword);
		model.addAttribute("message", message);
		return "marks";
	}

	@GetMapping("/new")
	public String showAddMarks(@RequestParam(required = false) Long studentId,
			@RequestParam(required = false) String returnTo,
			Model model) {
		StudentMarksDTO dto = new StudentMarksDTO();
		if (studentId != null) {
			dto.setStudentId(studentId);
		}
		model.addAttribute("marksDto", dto);
		model.addAttribute("studentList", studentService.getAllStudents());
		model.addAttribute("returnTo", returnTo);
		return "add-marks";
	}

	@PostMapping("/save")
	public String saveMarks(@Valid @ModelAttribute("marksDto") StudentMarksDTO marksDto,
			BindingResult bindingResult,
			@RequestParam(required = false) String returnTo,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("studentList", studentService.getAllStudents());
			model.addAttribute("returnTo", returnTo);
			return "add-marks";
		}

		marksService.saveOrUpdateMarks(marksDto);
		redirectAttributes.addAttribute("message", "Student marks saved successfully!!");
		if ("students".equals(returnTo)) {
			return "redirect:/students/list";
		}
		return "redirect:/marks/list";
	}

	@GetMapping("/{id}")
	public String viewMarks(@PathVariable Long id, Model model) {
		model.addAttribute("marks", marksService.getMarksById(id));
		return "view-marks";
	}

	@GetMapping("/{id}/edit")
	public String editMarks(@PathVariable Long id, Model model) {
		model.addAttribute("marksDto", marksService.getMarksById(id));
		return "edit-marks";
	}

	@PostMapping("/{id}/update")
	public String updateMarks(@PathVariable Long id,
			@Valid @ModelAttribute("marksDto") StudentMarksDTO marksDto,
			BindingResult bindingResult,
			Model model,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			StudentMarksDTO existing = marksService.getMarksById(id);
			marksDto.setId(id);
			marksDto.setStudentId(existing.getStudentId());
			marksDto.setStudentName(existing.getStudentName());
			marksDto.setStudentEmail(existing.getStudentEmail());
			return "edit-marks";
		}

		marksService.updateMarks(id, marksDto);
		redirectAttributes.addAttribute("message", "Student marks updated successfully!!");
		return "redirect:/marks/list";
	}

	@PostMapping("/{id}/delete")
	public String deleteMarks(@PathVariable Long id, RedirectAttributes redirectAttributes) {
		marksService.deleteMarks(id);
		redirectAttributes.addAttribute("message", "Marks record deleted successfully!!");
		return "redirect:/marks/list";
	}
}
