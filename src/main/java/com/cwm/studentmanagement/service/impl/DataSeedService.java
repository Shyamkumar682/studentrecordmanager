package com.cwm.studentmanagement.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.cwm.studentmanagement.model.Courses;
import com.cwm.studentmanagement.model.Enrollment;
import com.cwm.studentmanagement.model.StudentMarks;
import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.model.Users;
import com.cwm.studentmanagement.repository.CourseRepository;
import com.cwm.studentmanagement.repository.EnrollmentRepository;
import com.cwm.studentmanagement.repository.StudentMarksRepository;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.repository.UsersRepository;
import com.cwm.studentmanagement.service.StudentService;
import com.cwm.studentmanagement.util.PortalPasswordUtils;

@Service
@Transactional
public class DataSeedService {

	private static final Logger log = LoggerFactory.getLogger(DataSeedService.class);
	private static final int TARGET_TOTAL_STUDENTS = 130;
	private static final int TARGET_MIN_ENROLLMENTS = 50;

	private static final String[] FIRST_NAMES = {
			"Aarav", "Vivaan", "Aditya", "Vihaan", "Arjun", "Sai", "Reyansh", "Ayaan",
			"Krishna", "Ishaan", "Shaurya", "Atharv", "Ananya", "Diya", "Saanvi", "Aadhya",
			"Kiara", "Pari", "Myra", "Riya", "Kavya", "Neha", "Priya", "Pooja",
			"Rohan", "Karan", "Nikhil", "Siddharth", "Tanvi", "Meera"
	};

	private static final String[] LAST_NAMES = {
			"Sharma", "Verma", "Patel", "Gupta", "Singh", "Kumar", "Mehta", "Joshi",
			"Nair", "Reddy", "Iyer", "Kulkarni", "Deshmukh", "Chopra", "Malhotra",
			"Kapoor", "Bansal", "Agarwal", "Mishra", "Tiwari"
	};

	private static final String[] CITIES = {
			"Delhi", "Mumbai", "Pune", "Bengaluru", "Hyderabad",
			"Jaipur", "Lucknow", "Ahmedabad", "Chandigarh", "Indore"
	};

	private final UsersRepository usersRepository;
	private final StudentRepository studentRepository;
	private final CourseRepository courseRepository;
	private final EnrollmentRepository enrollmentRepository;
	private final StudentMarksRepository marksRepository;
	private final StudentService studentService;
	private final PasswordEncoder passwordEncoder;
	private final String adminUsername;
	private final String adminPassword;
	private final boolean seedDemoData;

	public DataSeedService(UsersRepository usersRepository,
			StudentRepository studentRepository,
			CourseRepository courseRepository,
			EnrollmentRepository enrollmentRepository,
			StudentMarksRepository marksRepository,
			StudentService studentService,
			PasswordEncoder passwordEncoder,
			@Value("${app.admin.username:Admin}") String adminUsername,
			@Value("${app.admin.password:}") String adminPassword,
			@Value("${app.seed-demo-data:false}") boolean seedDemoData) {
		this.usersRepository = usersRepository;
		this.studentRepository = studentRepository;
		this.courseRepository = courseRepository;
		this.enrollmentRepository = enrollmentRepository;
		this.marksRepository = marksRepository;
		this.studentService = studentService;
		this.passwordEncoder = passwordEncoder;
		this.adminUsername = adminUsername;
		this.adminPassword = adminPassword;
		this.seedDemoData = seedDemoData;
	}

	public void seedAll() {
		seedAdminUser();
		studentService.ensurePortalAccountsForExistingStudents();
		if (seedDemoData) {
			seedStudentsUpToTarget();
			seedSampleCourses();
			seedSampleEnrollments();
			seedSampleMarksExcludingLastTen();
		}
	}

	private void seedAdminUser() {
		Users admin = usersRepository.findByUsername(adminUsername).orElse(null);
		if (admin == null) {
			if (!StringUtils.hasText(adminPassword)) {
				log.warn("No Admin user found and ADMIN_PASSWORD is not set; skipping Admin bootstrap.");
				return;
			}
			admin = new Users();
			admin.setUsername(adminUsername);
			admin.setPassword(passwordEncoder.encode(adminPassword));
			admin.setActive(true);
			admin.setRole("ADMIN");
			usersRepository.save(admin);
		} else if (admin.getRole() == null || admin.getRole().isBlank()) {
			admin.setRole("ADMIN");
			usersRepository.save(admin);
		}
	}

	private void seedStudentsUpToTarget() {
		long existingCount = studentRepository.count();
		if (existingCount >= TARGET_TOTAL_STUDENTS) {
			return;
		}

		int needed = (int) (TARGET_TOTAL_STUDENTS - existingCount);
		log.info("Seeding {} sample students to reach {} total students", needed, TARGET_TOTAL_STUDENTS);

		int seq = (int) existingCount + 1;
		int created = 0;
		while (created < needed) {
			String firstName = FIRST_NAMES[(seq - 1) % FIRST_NAMES.length];
			String lastName = LAST_NAMES[((seq - 1) / FIRST_NAMES.length + seq) % LAST_NAMES.length];
			String city = CITIES[(seq - 1) % CITIES.length];
			String email = (firstName + "." + lastName + seq + "@student.in").toLowerCase();

			if (studentRepository.existsByEmailIgnoreCase(email) || usersRepository.existsByUsernameIgnoreCase(email)) {
				seq++;
				continue;
			}

			Students student = new Students();
			student.setFirstName(firstName);
			student.setLastName(lastName);
			student.setEmail(email);
			student.setPhoneNumber(String.format("98%08d", 10000000 + seq));
			student.setAddress("Sector " + ((seq % 25) + 1) + ", " + city);
			Students saved = studentRepository.save(student);

			String portalPassword = PortalPasswordUtils.generateDefaultPassword(saved.getFirstName(), saved.getId());
			saved.setPortalPassword(portalPassword);
			saved = studentRepository.save(saved);

			Users user = new Users();
			user.setUsername(email);
			user.setPassword(passwordEncoder.encode(portalPassword));
			user.setRole("STUDENT");
			user.setActive(true);
			user.setStudent(saved);
			usersRepository.save(user);

			created++;
			seq++;
		}
	}

	private void seedSampleCourses() {
		Object[][] sampleCourses = {
				{ "JAVA101", "Java Full Stack Development", "6 Months", new BigDecimal("25000.00"),
						"Core Java, Spring Boot, JPA, REST APIs, and frontend integration." },
				{ "SB201", "Spring Boot & Microservices", "4 Months", new BigDecimal("22000.00"),
						"Enterprise Spring Boot architecture, Spring Security, and cloud microservices." },
				{ "DSA202", "Data Structures & Algorithms", "3 Months", new BigDecimal("15000.00"),
						"Problem solving with arrays, trees, graphs, dynamic programming, and interviews." },
				{ "PY301", "Python & Data Science", "5 Months", new BigDecimal("24000.00"),
						"Python programming, NumPy, Pandas, visualization, and machine learning basics." },
				{ "REACT302", "Modern Frontend with React", "3 Months", new BigDecimal("18000.00"),
						"HTML5, CSS3, modern JavaScript, React hooks, and state management." },
				{ "DEV401", "Cloud & DevOps Fundamentals", "4 Months", new BigDecimal("26000.00"),
						"Linux, Docker, CI/CD pipelines, Kubernetes, and cloud deployment." }
		};

		for (Object[] c : sampleCourses) {
			String code = (String) c[0];
			if (!courseRepository.existsByCourseCodeIgnoreCase(code)) {
				Courses course = new Courses();
				course.setCourseCode(code);
				course.setCourseName((String) c[1]);
				course.setDuration((String) c[2]);
				course.setFee((BigDecimal) c[3]);
				course.setDescription((String) c[4]);
				courseRepository.save(course);
			}
		}
	}

	private void seedSampleEnrollments() {
		long existingEnrollments = enrollmentRepository.count();
		if (existingEnrollments >= TARGET_MIN_ENROLLMENTS) {
			return;
		}

		List<Students> students = studentRepository.findByActiveTrue();
		List<Courses> courses = courseRepository.findByActiveTrue(Sort.by("id"));
		if (students.isEmpty() || courses.isEmpty()) {
			return;
		}

		long total = existingEnrollments;
		LocalDateTime now = LocalDateTime.now();

		for (int i = 0; i < students.size() && total < TARGET_MIN_ENROLLMENTS; i++) {
			Students student = students.get(i);
			int coursesForStudent = (i % 3) + 1;
			for (int j = 0; j < coursesForStudent && total < TARGET_MIN_ENROLLMENTS; j++) {
				Courses course = courses.get((i + j) % courses.size());
				if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
					continue;
				}
				Enrollment enrollment = new Enrollment();
				enrollment.setStudent(student);
				enrollment.setCourse(course);
				enrollment.setEnrolledDate(now.minusDays(i % 10));
				enrollmentRepository.save(enrollment);
				total++;
			}
		}
		log.info("Total enrollments in database: {}", total);
	}

	private void seedSampleMarksExcludingLastTen() {
		List<Students> students = studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
		if (students.size() <= 10) {
			return;
		}
		int targetWithMarks = students.size() - 10;
		if (marksRepository.count() >= targetWithMarks) {
			return;
		}

		int added = 0;
		for (int i = 0; i < targetWithMarks; i++) {
			Students student = students.get(i);
			if (marksRepository.findByStudentId(student.getId()).isPresent()) {
				continue;
			}
			StudentMarks marks = new StudentMarks();
			marks.setStudent(student);
			marks.setJavaMarks(55 + ((i * 7) % 44));
			marks.setIiotMarks(52 + ((i * 11) % 46));
			marks.setSensingTechnologyMarks(50 + ((i * 13) % 47));
			marks.setDigitalElectronicMarks(54 + ((i * 5) % 44));
			marks.setComputerNetworkMarks(56 + ((i * 9) % 43));
			marks.setProbabilityMarks(53 + ((i * 17) % 45));
			marksRepository.save(marks);
			added++;
		}
		log.info("Seeded marks for {} students (excluding last 10 records). Total marks records: {}",
				added, marksRepository.count());
	}
}
