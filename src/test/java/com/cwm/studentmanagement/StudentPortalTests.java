package com.cwm.studentmanagement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.cwm.studentmanagement.model.Students;
import com.cwm.studentmanagement.repository.EnrollmentRepository;
import com.cwm.studentmanagement.repository.StudentMarksRepository;
import com.cwm.studentmanagement.repository.StudentRepository;
import com.cwm.studentmanagement.repository.UsersRepository;
import com.cwm.studentmanagement.service.StudentService;
import com.cwm.studentmanagement.util.PortalPasswordUtils;

@SpringBootTest
class StudentPortalTests {

	private static final String TEST_EMAIL = "portal.test.student@example.com";

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private UsersRepository usersRepository;

	@Autowired
	private EnrollmentRepository enrollmentRepository;

	@Autowired
	private StudentMarksRepository marksRepository;

	@Autowired
	private StudentService studentService;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
		cleanupTestStudent();
	}

	@AfterEach
	void tearDown() {
		cleanupTestStudent();
	}

	private void cleanupTestStudent() {
		studentRepository.findByEmailIgnoreCase(TEST_EMAIL)
				.ifPresent(s -> studentService.deleteStudent(s.getId()));
	}

	@Test
	void generatesFirstFourLettersPlusSerialNoPassword() {
		assertThat(PortalPasswordUtils.generateDefaultPassword("Rahul", 5L)).isEqualTo("Rahu5");
		assertThat(PortalPasswordUtils.generateDefaultPassword("Om", 12L)).isEqualTo("Om12");
		assertThat(PortalPasswordUtils.generateDefaultPassword("A. K. Verma", 3L)).isEqualTo("AKVe3");
		assertThat(PortalPasswordUtils.generateDefaultPassword("  Shyam  ", 8L)).isEqualTo("Shya8");
		assertThat(PortalPasswordUtils.generateDefaultPassword("", 4L)).isEqualTo("4");
	}

	@Test
	void adminOnlyRegistrationAndStudentPortalLoginFlow() throws Exception {
		// 1. Public student self-registration is blocked (redirects to student login)
		mockMvc.perform(get("/student/register"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/login"));

		mockMvc.perform(post("/student/register")
				.with(csrf())
				.param("firstName", "Vikram")
				.param("lastName", "Mehta")
				.param("email", TEST_EMAIL))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/login"));

		assertThat(studentRepository.findByEmailIgnoreCase(TEST_EMAIL)).isEmpty();

		// 2. Admin logs in and registers the Student ID on the Admin Portal
		MvcResult adminLogin = mockMvc.perform(post("/login")
				.with(csrf())
				.param("username", "Admin")
				.param("password", "admin@123"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/dashboard"))
				.andReturn();

		MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
		assertThat(adminSession).isNotNull();

		mockMvc.perform(post("/students/save")
				.session(adminSession)
				.with(csrf())
				.param("firstName", "Vikram")
				.param("lastName", "Mehta")
				.param("email", TEST_EMAIL)
				.param("phoneNumber", "9876543210")
				.param("address", "Pune"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/students/list?message=Student+is+added+successfully%21%21"));

		Students saved = studentRepository.findByEmailIgnoreCase(TEST_EMAIL).orElseThrow();
		String expectedDefaultPassword = "Vikr" + saved.getId();
		assertThat(saved.getPortalPassword()).isEqualTo(expectedDefaultPassword);
		assertThat(usersRepository.findByStudentId(saved.getId())).isPresent();

		// 3. Admin sees the fixed password on Admin Portal and can search student by ID
		mockMvc.perform(get("/students/" + saved.getId()).session(adminSession))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString(expectedDefaultPassword)));

		mockMvc.perform(get("/students/list").param("keyword", String.valueOf(saved.getId())).session(adminSession))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString(TEST_EMAIL)));

		mockMvc.perform(get("/enrollments/enrollmentList").param("keyword", String.valueOf(saved.getId())).session(adminSession))
				.andExpect(status().isOk());

		mockMvc.perform(get("/marks/list").param("keyword", String.valueOf(saved.getId())).session(adminSession))
				.andExpect(status().isOk());

		// 4. Student logs in with Email ID and First4Letters+SerialNo password
		MvcResult studentLogin = mockMvc.perform(post("/student/login")
				.with(csrf())
				.param("email", TEST_EMAIL.toUpperCase())
				.param("password", expectedDefaultPassword))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/dashboard"))
				.andReturn();

		MockHttpSession studentSession = (MockHttpSession) studentLogin.getRequest().getSession(false);
		assertThat(studentSession).isNotNull();

		// 5. Student can view dashboard (with top Logout button) & download CSV, but is blocked from Admin routes
		mockMvc.perform(get("/student/dashboard").session(studentSession))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Vikram Mehta")))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"/student/logout\"")));

		// Verify Admin dashboard has top Logout button and at least 130 students & seeded enrollments
		mockMvc.perform(get("/dashboard").session(adminSession))
				.andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("action=\"/logout\"")));

		assertThat(studentRepository.count()).isGreaterThanOrEqualTo(130L);
		assertThat(enrollmentRepository.count()).isGreaterThan(0L);
		assertThat(marksRepository.count()).isGreaterThanOrEqualTo(120L);

		mockMvc.perform(get("/student/record/download").session(studentSession))
				.andExpect(status().isOk());

		mockMvc.perform(get("/students/list").session(studentSession))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/dashboard"));

		// 6. Admin fixes a custom password on Admin Portal
		mockMvc.perform(post("/students/" + saved.getId() + "/update")
				.session(adminSession)
				.with(csrf())
				.param("firstName", "Vikram")
				.param("lastName", "Mehta")
				.param("email", TEST_EMAIL)
				.param("phoneNumber", "9876543210")
				.param("address", "Pune")
				.param("active", "true")
				.param("portalPassword", "Vikr@99"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/students/list?message=Student+is+updated+successfully%21%21"));

		mockMvc.perform(post("/student/login")
				.with(csrf())
				.param("email", TEST_EMAIL)
				.param("password", expectedDefaultPassword))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/login?error"));

		mockMvc.perform(post("/student/login")
				.with(csrf())
				.param("email", TEST_EMAIL)
				.param("password", "Vikr@99"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/student/dashboard"));

		// 7. Admin resets password back to First4Letters+SerialNo
		mockMvc.perform(post("/students/" + saved.getId() + "/reset-password")
				.session(adminSession)
				.with(csrf()))
				.andExpect(status().is3xxRedirection());

		assertThat(studentRepository.findById(saved.getId()).orElseThrow().getPortalPassword())
				.isEqualTo(expectedDefaultPassword);
	}

	@Test
	void allowsCreatingStudentWithoutSurname() throws Exception {
		String noSurnameEmail = "nosurname.test@example.com";
		studentRepository.findByEmailIgnoreCase(noSurnameEmail)
				.ifPresent(s -> studentService.deleteStudent(s.getId()));
		try {
			MvcResult adminLogin = mockMvc.perform(post("/login")
					.with(csrf())
					.param("username", "Admin")
					.param("password", "admin@123"))
					.andExpect(status().is3xxRedirection())
					.andReturn();

			MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
			assertThat(adminSession).isNotNull();

			mockMvc.perform(post("/students/save")
					.session(adminSession)
					.with(csrf())
					.param("firstName", "Kiran")
					.param("lastName", "")
					.param("email", noSurnameEmail))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/students/list?message=Student+is+added+successfully%21%21"));

			Students saved = studentRepository.findByEmailIgnoreCase(noSurnameEmail).orElseThrow();
			assertThat(saved.getFullName()).isEqualTo("Kiran");
			assertThat(saved.getPortalPassword()).isEqualTo("Kira" + saved.getId());
			assertThat(marksRepository.findByStudentId(saved.getId())).isEmpty();
		} finally {
			studentRepository.findByEmailIgnoreCase(noSurnameEmail)
					.ifPresent(s -> studentService.deleteStudent(s.getId()));
		}
	}

	@Test
	void allowsCreatingStudentWithOptionalMarksAndRejectsPartialMarks() throws Exception {
		String withMarksEmail = "optional.marks@example.com";
		String partialMarksEmail = "partial.marks@example.com";
		studentRepository.findByEmailIgnoreCase(withMarksEmail)
				.ifPresent(s -> studentService.deleteStudent(s.getId()));
		studentRepository.findByEmailIgnoreCase(partialMarksEmail)
				.ifPresent(s -> studentService.deleteStudent(s.getId()));
		try {
			MvcResult adminLogin = mockMvc.perform(post("/login")
					.with(csrf())
					.param("username", "Admin")
					.param("password", "admin@123"))
					.andExpect(status().is3xxRedirection())
					.andReturn();

			MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
			assertThat(adminSession).isNotNull();

			// Partial marks should return validation error and not create student
			mockMvc.perform(post("/students/save")
					.session(adminSession)
					.with(csrf())
					.param("firstName", "Riya")
					.param("email", partialMarksEmail)
					.param("addMarks", "true")
					.param("javaMarks", "85"))
					.andExpect(status().isOk());
			assertThat(studentRepository.findByEmailIgnoreCase(partialMarksEmail)).isEmpty();

			// Complete optional marks should save student + marks together
			mockMvc.perform(post("/students/save")
					.session(adminSession)
					.with(csrf())
					.param("firstName", "Riya")
					.param("lastName", "Kapoor")
					.param("email", withMarksEmail)
					.param("addMarks", "true")
					.param("javaMarks", "85")
					.param("iiotMarks", "80")
					.param("sensingTechnologyMarks", "78")
					.param("digitalElectronicMarks", "88")
					.param("computerNetworkMarks", "90")
					.param("probabilityMarks", "89"))
					.andExpect(status().is3xxRedirection())
					.andExpect(redirectedUrl("/students/list?message=Student+is+added+successfully%21%21"));

			Students saved = studentRepository.findByEmailIgnoreCase(withMarksEmail).orElseThrow();
			assertThat(marksRepository.findByStudentId(saved.getId())).isPresent();

			// Verify /students/list shows Added for student with marks, and Add Marks for student without marks
			String withoutMarksEmail = "without.marks.list@example.com";
			studentRepository.findByEmailIgnoreCase(withoutMarksEmail)
					.ifPresent(s -> studentService.deleteStudent(s.getId()));
			try {
				mockMvc.perform(post("/students/save")
						.session(adminSession)
						.with(csrf())
						.param("firstName", "Kunal")
						.param("email", withoutMarksEmail))
						.andExpect(status().is3xxRedirection());

				Students unmarked = studentRepository.findByEmailIgnoreCase(withoutMarksEmail).orElseThrow();

				mockMvc.perform(get("/students/list").param("keyword", String.valueOf(unmarked.getId())).session(adminSession))
						.andExpect(status().isOk())
						.andExpect(content().string(org.hamcrest.Matchers.containsString("Add Marks")))
						.andExpect(content().string(org.hamcrest.Matchers.containsString("studentId=" + unmarked.getId())));

				mockMvc.perform(get("/students/list").param("keyword", String.valueOf(saved.getId())).session(adminSession))
						.andExpect(status().isOk())
						.andExpect(content().string(org.hamcrest.Matchers.not(
								org.hamcrest.Matchers.containsString("studentId=" + saved.getId()))))
						.andExpect(content().string(org.hamcrest.Matchers.not(
								org.hamcrest.Matchers.containsString("soft-badge-success"))));
			} finally {
				studentRepository.findByEmailIgnoreCase(withoutMarksEmail)
						.ifPresent(s -> studentService.deleteStudent(s.getId()));
			}
		} finally {
			studentRepository.findByEmailIgnoreCase(withMarksEmail)
					.ifPresent(s -> studentService.deleteStudent(s.getId()));
			studentRepository.findByEmailIgnoreCase(partialMarksEmail)
					.ifPresent(s -> studentService.deleteStudent(s.getId()));
		}
	}
}
