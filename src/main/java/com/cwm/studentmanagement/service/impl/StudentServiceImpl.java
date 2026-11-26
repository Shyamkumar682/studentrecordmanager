package com.cwm.studentmanagement.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.cwm.studentmanagement.dto.CourseDTO;
import com.cwm.studentmanagement.dto.StudentDTO;
import com.cwm.studentmanagement.model.Courses;
import com.cwm.studentmanagement.model.Enrollment;
import com.cwm.studentmanagement.model.StudentMarks;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.model.Users;
import com.cwm.studentmanagement.repository.StudentMarksRepository;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.repository.UsersRepository;
import com.cwm.studentmanagement.service.StudentService;
import com.cwm.studentmanagement.util.PortalPasswordUtils;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {
	
	private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);
	
	private final StudentRepository studentRepository;
	private final StudentMarksRepository marksRepository;
	private final UsersRepository usersRepository;
	private final PasswordEncoder passwordEncoder;
	private final ModelMapper mapper;
	
	public StudentServiceImpl(StudentRepository studentRepository,
			StudentMarksRepository marksRepository,
			UsersRepository usersRepository,
			PasswordEncoder passwordEncoder,
			ModelMapper mapper) {
		this.studentRepository = studentRepository;
		this.marksRepository = marksRepository;
		this.usersRepository = usersRepository;
		this.passwordEncoder = passwordEncoder;
		this.mapper = mapper;
	}

	@Override
	public boolean existsByEmailIgnoreCase(String email) {
		log.info("email from create student");
		
		return studentRepository.existsByEmailIgnoreCase(email);
	}

	@Override
	public boolean isLoginUsernameTaken(String email, Long excludeStudentId) {
		if (!StringUtils.hasText(email)) {
			return false;
		}
		String normalized = email.trim();
		return excludeStudentId == null
				? usersRepository.existsByUsernameIgnoreCase(normalized)
				: usersRepository.existsByUsernameIgnoreCaseAndStudentIdNot(normalized, excludeStudentId);
	}

	@Override
	public StudentDTO createStudent(StudentDTO studentDTO) {
		log.info("saving student data");
		
		Students students = mapper.map(studentDTO, Students.class);
		students.setFirstName(studentDTO.getFirstName().trim());
		students.setLastName(StringUtils.hasText(studentDTO.getLastName()) ? studentDTO.getLastName().trim() : "");
		students.setEmail(studentDTO.getEmail().trim());
		String customPassword = StringUtils.hasText(studentDTO.getPortalPassword())
				? studentDTO.getPortalPassword().trim()
				: null;
		students.setPortalPassword(customPassword);
		Students saved = studentRepository.save(students);

		String portalPassword = resolvePortalPassword(customPassword, saved.getFirstName(), saved.getId());
		if (!portalPassword.equals(saved.getPortalPassword())) {
			saved.setPortalPassword(portalPassword);
			saved = studentRepository.save(saved);
		}
		syncStudentUserAccount(saved, portalPassword);
		saveOptionalInitialMarks(saved, studentDTO);
		
		return mapper.map(saved, StudentDTO.class);
	}

	private void saveOptionalInitialMarks(Students student, StudentDTO dto) {
		if (!dto.hasAllMarks()) {
			return;
		}
		StudentMarks marks = new StudentMarks();
		marks.setStudent(student);
		marks.setJavaMarks(dto.getJavaMarks());
		marks.setIiotMarks(dto.getIiotMarks());
		marks.setSensingTechnologyMarks(dto.getSensingTechnologyMarks());
		marks.setDigitalElectronicMarks(dto.getDigitalElectronicMarks());
		marks.setComputerNetworkMarks(dto.getComputerNetworkMarks());
		marks.setProbabilityMarks(dto.getProbabilityMarks());
		marksRepository.save(marks);
	}

	@Override
	public Page<StudentDTO> getStudents(int page, int size) {
		return getStudents(page, size, null);
	}

	@Override
	@Transactional(readOnly = true)
	public Page<StudentDTO> getStudents(int page, int size, String keyword) {
		log.info("list of student from: {}, keyword: {}", page, keyword);
		
		PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Direction.DESC, "id"));
		Page<Students> result = StringUtils.hasText(keyword)
				? studentRepository.searchActiveStudents(keyword.trim(), pageRequest)
				: studentRepository.findByActiveTrue(pageRequest);

		Map<Long, Long> marksIdByStudentId = new HashMap<>();
		if (!result.isEmpty()) {
			List<Long> studentIds = result.getContent().stream().map(Students::getId).toList();
			for (Object[] row : marksRepository.findMarksIdsByStudentIds(studentIds)) {
				marksIdByStudentId.put((Long) row[0], (Long) row[1]);
			}
		}

		return result.map(student -> {
			StudentDTO dto = mapper.map(student, StudentDTO.class);
			dto.setMarksId(marksIdByStudentId.get(student.getId()));
			return dto;
		});
	}

	@Override
	@Transactional(readOnly = true)
	public StudentDTO getStudentById(Long id) {
		Students student = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No student found"));

			return mapper.map(student, StudentDTO.class);
	}

	@Override
	@Transactional(readOnly = true)
	public StudentDTO getStudentByEmail(String email) {
		Students student = studentRepository.findByEmailIgnoreCase(email.trim())
				.orElseThrow(() -> new RuntimeException("No student found for email: " + email));
		return mapper.map(student, StudentDTO.class);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CourseDTO> getEnrolledCoursesByStudentId(Long studentId) {
		return studentRepository.findEnrolledStudentCourseDetails(studentId)
				.map(s -> s.getEnrollments().stream()
						.map(Enrollment::getCourse)
						.map(course -> mapper.map(course, CourseDTO.class))
						.collect(Collectors.toList()))
				.orElseGet(List::of);
	}

	@Override
	public boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id) {
		log.info("email from update student");
		
		return studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
	}

	@Override
	public StudentDTO updateStudent(Long id, StudentDTO studentDTO) {
		Students student = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No student found"));
		
		mapper.map(studentDTO, student);
		student.setFirstName(studentDTO.getFirstName().trim());
		student.setLastName(StringUtils.hasText(studentDTO.getLastName()) ? studentDTO.getLastName().trim() : "");
		student.setEmail(studentDTO.getEmail().trim());
		String portalPassword = resolvePortalPassword(studentDTO.getPortalPassword(), student.getFirstName(), student.getId());
		student.setPortalPassword(portalPassword);
		
		Students updated = studentRepository.save(student);
		syncStudentUserAccount(updated, portalPassword);
		
		return mapper.map(updated, StudentDTO.class);
	}

	@Override
	public StudentDTO resetPortalPassword(Long id) {
		Students student = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No student found"));
		String defaultPassword = PortalPasswordUtils.generateDefaultPassword(student.getFirstName(), student.getId());
		student.setPortalPassword(defaultPassword);
		Students updated = studentRepository.save(student);
		syncStudentUserAccount(updated, defaultPassword);
		return mapper.map(updated, StudentDTO.class);
	}

	@Override
	public void ensurePortalAccountsForExistingStudents() {
		for (Students student : studentRepository.findAll()) {
			String legacyPrefixOnly = PortalPasswordUtils.extractFirstFourLetters(student.getFirstName());
			String current = student.getPortalPassword();
			String requested = (current == null || current.isBlank() || current.equals(legacyPrefixOnly))
					? null
					: current;
			String portalPassword = resolvePortalPassword(requested, student.getFirstName(), student.getId());
			boolean changed = !portalPassword.equals(current);
			if (changed) {
				student.setPortalPassword(portalPassword);
				student = studentRepository.save(student);
			}
			if (changed || usersRepository.findByStudentId(student.getId()).isEmpty()) {
				syncStudentUserAccount(student, portalPassword);
			}
		}
	}

	@Override
	public void deleteStudent(Long id) {
		Students student = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No student found"));
		marksRepository.deleteByStudentId(id);
		usersRepository.deleteByStudentId(id);
		studentRepository.delete(student);
	}

	private String resolvePortalPassword(String requestedPassword, String firstName, Long serialNo) {
		if (StringUtils.hasText(requestedPassword)) {
			return requestedPassword.trim();
		}
		return PortalPasswordUtils.generateDefaultPassword(firstName, serialNo);
	}

	private void syncStudentUserAccount(Students student, String rawPassword) {
		String normalizedUsername = student.getEmail().trim().toLowerCase();
		Users user = usersRepository.findByStudentId(student.getId())
				.or(() -> usersRepository.findByUsernameIgnoreCase(normalizedUsername))
				.orElseGet(Users::new);
		user.setUsername(normalizedUsername);
		user.setPassword(passwordEncoder.encode(rawPassword));
		user.setRole("STUDENT");
		user.setActive(student.isActive());
		user.setStudent(student);
		usersRepository.save(user);
	}

	@Override
	@Transactional(readOnly = true)
	public byte[] exportStudentRecordCsv(Long id) {
		Students student = studentRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("No student found"));
		Optional<Students> enrolledStudent = studentRepository.findEnrolledStudentCourseDetails(id);
		Optional<StudentMarks> marksOpt = marksRepository.findByStudentId(id);

		StringBuilder csv = new StringBuilder();
		csv.append("Section,Field,Value\n");
		appendCsvRow(csv, "Student", "ID", String.valueOf(student.getId()));
		appendCsvRow(csv, "Student", "Full Name", student.getFullName());
		appendCsvRow(csv, "Student", "Email", student.getEmail());
		appendCsvRow(csv, "Student", "Phone Number", student.getPhoneNumber());
		appendCsvRow(csv, "Student", "Active", student.isActive() ? "Yes" : "No");
		appendCsvRow(csv, "Student", "Address", student.getAddress());

		csv.append("\nEnrolled Courses\n");
		csv.append("Course Code,Course Name,Duration,Fee\n");
		if (enrolledStudent.isPresent() && !enrolledStudent.get().getEnrollments().isEmpty()) {
			for (Enrollment enrollment : enrolledStudent.get().getEnrollments()) {
				Courses c = enrollment.getCourse();
				csv.append(escapeCsv(c.getCourseCode())).append(',')
						.append(escapeCsv(c.getCourseName())).append(',')
						.append(escapeCsv(c.getDuration())).append(',')
						.append(escapeCsv(c.getFee() != null ? c.getFee().toPlainString() : ""))
						.append('\n');
			}
		} else {
			csv.append("None,,,\n");
		}

		csv.append("\nAcademic Marks\n");
		csv.append("Subject,Marks Obtained,Max Marks\n");
		if (marksOpt.isPresent()) {
			StudentMarks m = marksOpt.get();
			int total = m.getJavaMarks() + m.getIiotMarks() + m.getSensingTechnologyMarks()
					+ m.getDigitalElectronicMarks() + m.getComputerNetworkMarks() + m.getProbabilityMarks();
			double pct = Math.round((total / 6.0) * 100.0) / 100.0;
			csv.append("Java,").append(m.getJavaMarks()).append(",100\n");
			csv.append("IIOT,").append(m.getIiotMarks()).append(",100\n");
			csv.append("Sensing Technology,").append(m.getSensingTechnologyMarks()).append(",100\n");
			csv.append("Digital Electronic,").append(m.getDigitalElectronicMarks()).append(",100\n");
			csv.append("Computer Network,").append(m.getComputerNetworkMarks()).append(",100\n");
			csv.append("Probability,").append(m.getProbabilityMarks()).append(",100\n");
			csv.append("Total,").append(total).append(",600\n");
			csv.append("Percentage,").append(pct).append("%,100%\n");
		} else {
			csv.append("No marks recorded,,\n");
		}

		return csv.toString().getBytes(StandardCharsets.UTF_8);
	}

	private void appendCsvRow(StringBuilder csv, String section, String field, String value) {
		csv.append(escapeCsv(section)).append(',')
				.append(escapeCsv(field)).append(',')
				.append(escapeCsv(value)).append('\n');
	}

	private String escapeCsv(String value) {
		if (value == null) {
			return "";
		}
		String escaped = value.replace("\"", "\"\"");
		if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
			return "\"" + escaped + "\"";
		}
		return escaped;
	}
	
	@Override
	public List<StudentDTO> getAllStudents() {
		return studentRepository.findByActiveTrue().stream()
				.map(student -> mapper.map(student, StudentDTO.class))
				.collect(Collectors.toList());
	}

	
	
	
	
	
	
	
	
	
	
	
}
