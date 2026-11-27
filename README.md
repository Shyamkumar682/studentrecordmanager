# Student Management System (RMS Portal)

A full-stack **Student Management System** built with **Spring Boot 4**, **Spring Security**, **Spring Data JPA**, **MySQL**, and **Thymeleaf**, featuring separate **Admin Console** and **Student Portal** experiences.

---

## Tech Stack

- **Backend:** Java 21, Spring Boot `4.0.0`, Spring Web MVC, Spring Security, Spring Data JPA, Jakarta Validation, ModelMapper `3.2.3`
- **Frontend:** Thymeleaf, Bootstrap `5.3.3`, Bootstrap Icons `1.11.3`, Custom CSS
- **Database:** MySQL (`mysql-connector-j`)
- **Build Tool:** Maven Wrapper (`mvnw` / `mvnw.cmd`)

---

## Features

### Admin Console (`ROLE_ADMIN`)
- **Dashboard (`/dashboard`):** Displays total active students, active courses, top performing course, monthly enrollments, and recently enrolled students.
- **Student Management (`/students/list`):**
  - Search students by **Student ID**, name, email, or phone number.
  - Add (`/students/new`) and edit (`/students/{id}/edit`) student records (surname/`lastName` is optional).
  - Optionally enter subject marks directly when adding a new student.
  - Quick **Add Marks** action in the student directory for students who do not have marks yet.
  - View and manage each student's fixed **Portal Login Password**, or reset it back to the default format (`<First 4 letters of First Name><Student ID>`, e.g., `Rahul` with ID `5` → `Rahu5`).
  - Export student profile, courses, and marks as CSV (`/students/{id}/download`) or Print/PDF.
- **Course Management (`/course/list`):** Create, search, view, edit, and delete courses (`courseCode`, `courseName`, `duration`, `fee`, `description`).
- **Course Enrollments (`/enrollments/enrollmentList`):** Multi-select course enrollment with live fee calculation, search by Student ID/name/email, and detailed enrollment views.
- **Academic Marks (`/marks/list`):** Manage marks (0–100) across 6 subjects (`Java`, `IIOT`, `Sensing Technology`, `Digital Electronic`, `Computer Network`, `Probability`) with live total, percentage, and grade (`A+` to `F`) calculation.

### Student Portal (`ROLE_STUDENT`)
- **Student Login (`/student/login`):** Students sign in using their **Email ID** (case-insensitive) and the **Portal Password** set on the Admin Portal (default: `<First 4 letters of First Name><Student ID>`). Student ID registration is restricted to Admins only.
- **Student Dashboard (`/student/dashboard`):** View personal profile details, enrolled courses, total course fees, subject-wise marks/grades, and export/print their own academic record (`/student/record/download`).
- **Role Isolation:** Separate Spring Security filter chains ensure `ROLE_STUDENT` users can only access `/student/**` routes and cannot access Admin routes.

### Seeded Sample Data
When `app.seed-demo-data=true` (`SEED_DEMO_DATA=true`), `DataSeedService` seeds sample data on startup:
- **130** total students with generated `STUDENT` portal accounts
- **6** sample courses (`JAVA101`, `SB201`, `DSA202`, `PY301`, `REACT302`, `DEV401`)
- **50** sample course enrollments
- Sample marks for all students **except the last 10 records** (so the **Add Marks** workflow can be tested immediately on the newest students)

The initial Admin user (`ADMIN_USERNAME`, default `Admin`) is created on startup when `ADMIN_PASSWORD` (`app.admin.password`) is set.

---

## Prerequisites

- **Java 21+** (tested with JDK 24 targeting Java 21)
- **MySQL 8+** running on `localhost:3306` (or a cloud MySQL instance)

---

## Configuration

Secrets and environment-specific settings are kept out of version control.

### Local Development
Create an `application-local.properties` file in the project root (ignored by `.gitignore`):

```properties
# application-local.properties (not committed to Git)
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
app.admin.password=your_admin_password
app.seed-demo-data=true
```

### Environment Variables (Production / Cloud Hosting)

| Variable | Description | Default |
|---|---|---|
| `PORT` | HTTP server port | `8080` |
| `DB_URL` | JDBC MySQL connection URL | `jdbc:mysql://localhost:3306/student_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC` |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_PASSWORD` | MySQL password | *(empty)* |
| `ADMIN_USERNAME` | Initial Admin login username | `Admin` |
| `ADMIN_PASSWORD` | Initial Admin login password (required on fresh DB) | *(empty)* |
| `SEED_DEMO_DATA` | Seed sample students/courses/marks (`true`/`false`) | `false` |
| `LOG_DIR` | Directory for log files | `logs` |

[`src/main/resources/application.properties`](src/main/resources/application.properties) automatically reads `application-local.properties` (if present) and these environment variables, and enables `server.forward-headers-strategy=framework` for HTTPS reverse proxies.

---

## Running the Application

### Windows (PowerShell)
```powershell
.\mvnw.cmd spring-boot:run
```

### Linux / macOS
```bash
./mvnw spring-boot:run
```

### Docker
```bash
docker build -t studentmanagement .
docker run -p 8080:8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/student_mgmt_db?createDatabaseIfNotExist=true&serverTimezone=UTC" \
  -e DB_USERNAME="your_mysql_username" \
  -e DB_PASSWORD="your_mysql_password" \
  -e ADMIN_PASSWORD="your_admin_password" \
  studentmanagement
```

Once started, open **http://localhost:8080** in your browser:
- **Admin Login:** `http://localhost:8080/login` (use your configured `ADMIN_USERNAME` and `ADMIN_PASSWORD`)
- **Student Portal Login:** `http://localhost:8080/student/login` (use a student's registered Email ID and their Portal Password shown in the Admin Student Directory)

---

## Running Tests

Ensure MySQL is running, then execute:

```powershell
.\mvnw.cmd test
```

Tests in [`StudentPortalTests.java`](src/test/java/com/cwm/studentmanagement/StudentPortalTests.java) and [`StudentmanagementApplicationTests.java`](src/test/java/com/cwm/studentmanagement/StudentmanagementApplicationTests.java) verify context loading, password generation, Admin-only student registration, role-based access control, Student ID search, optional surnames, and optional marks entry.
