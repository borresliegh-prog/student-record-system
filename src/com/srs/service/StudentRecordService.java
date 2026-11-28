package com.srs.service;

import com.srs.exception.CourseNotFoundException;
import com.srs.exception.DataPersistenceException;
import com.srs.exception.DuplicateEnrollmentException;
import com.srs.exception.InvalidGradeException;
import com.srs.exception.StudentNotFoundException;
import com.srs.exception.ValidationException;
import com.srs.model.Course;
import com.srs.model.Enrollment;
import com.srs.model.Student;
import com.srs.repository.Repository;
import com.srs.repository.SqliteEnrollmentRepository;
import com.srs.util.SimplePdfExporter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Core application service handling validation, student/course management,
 * enrollment, grade recording, GPA computation, and transcript generation.
 */
public class StudentRecordService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final Repository<Student, String> studentRepo;
    private final Repository<Course, String> courseRepo;
    private final SqliteEnrollmentRepository enrollmentRepo;
    private final GpaCalculator gpaCalculator;

    public StudentRecordService(
            Repository<Student, String> studentRepo,
            Repository<Course, String> courseRepo,
            SqliteEnrollmentRepository enrollmentRepo,
            GpaCalculator gpaCalculator) {
        this.studentRepo = studentRepo;
        this.courseRepo = courseRepo;
        this.enrollmentRepo = enrollmentRepo;
        this.gpaCalculator = gpaCalculator;
    }

    public void registerStudent(Student student) throws ValidationException, DataPersistenceException {
        validateStudent(student);
        if (studentRepo.findById(student.getStudentId()).isPresent()) {
            throw new ValidationException("Student ID '" + student.getStudentId() + "' already exists.");
        }
        studentRepo.save(student);
    }

    public void updateStudent(Student student) throws ValidationException, StudentNotFoundException, DataPersistenceException {
        validateStudent(student);
        if (studentRepo.findById(student.getStudentId()).isEmpty()) {
            throw new StudentNotFoundException("Student not found: " + student.getStudentId());
        }
        studentRepo.update(student);
    }

    public void deleteStudent(String studentId) throws StudentNotFoundException, DataPersistenceException {
        if (!studentRepo.deleteById(studentId)) {
            throw new StudentNotFoundException("Student not found: " + studentId);
        }
    }

    public List<Student> getAllStudents() throws DataPersistenceException {
        return studentRepo.findAll();
    }

    public Student getStudentWithEnrollments(String studentId) throws StudentNotFoundException, DataPersistenceException {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found: " + studentId));
        student.setEnrollments(enrollmentRepo.findByStudentId(studentId));
        return student;
    }

    public void addCourse(Course course) throws ValidationException, DataPersistenceException {
        validateCourse(course);
        if (courseRepo.findById(course.getCourseCode()).isPresent()) {
            throw new ValidationException("Course code '" + course.getCourseCode() + "' already exists.");
        }
        courseRepo.save(course);
    }

    public void updateCourse(Course course) throws ValidationException, CourseNotFoundException, DataPersistenceException {
        validateCourse(course);
        if (courseRepo.findById(course.getCourseCode()).isEmpty()) {
            throw new CourseNotFoundException("Course not found: " + course.getCourseCode());
        }
        courseRepo.update(course);
    }

    public void deleteCourse(String courseCode) throws CourseNotFoundException, DataPersistenceException {
        if (!courseRepo.deleteById(courseCode)) {
            throw new CourseNotFoundException("Course not found: " + courseCode);
        }
    }

    public List<Course> getAllCourses() throws DataPersistenceException {
        return courseRepo.findAll();
    }

    public Enrollment enrollStudent(String studentId, String courseCode, String semester)
            throws ValidationException, StudentNotFoundException, CourseNotFoundException,
            DuplicateEnrollmentException, DataPersistenceException {
        if (isBlank(semester)) {
            throw new ValidationException("Semester cannot be blank (e.g., 2026-1st Sem).");
        }
        String normalizedSemester = semester.trim();

        if (studentRepo.findById(studentId).isEmpty()) {
            throw new StudentNotFoundException("Student not found: " + studentId);
        }
        Course course = courseRepo.findById(courseCode)
                .orElseThrow(() -> new CourseNotFoundException("Course not found: " + courseCode));

        if (enrollmentRepo.exists(studentId, courseCode, normalizedSemester)) {
            throw new DuplicateEnrollmentException(
                    String.format("Student %s is already enrolled in %s for %s.", studentId, courseCode, normalizedSemester));
        }

        Enrollment enrollment = new Enrollment(0, studentId, course, normalizedSemester, null);
        return enrollmentRepo.save(enrollment);
    }

    public void recordGrade(int enrollmentId, double numericGrade)
            throws InvalidGradeException, ValidationException, DataPersistenceException {
        if (Double.isNaN(numericGrade) || numericGrade < 0.0 || numericGrade > 100.0) {
            throw new InvalidGradeException("Grade must be between 0.0 and 100.0.");
        }
        if (enrollmentRepo.findById(enrollmentId).isEmpty()) {
            throw new ValidationException("Enrollment record #" + enrollmentId + " does not exist.");
        }
        double rounded = Math.round(numericGrade * 100.0) / 100.0;
        enrollmentRepo.updateGrade(enrollmentId, rounded);
    }

    public void dropEnrollment(int enrollmentId) throws ValidationException, DataPersistenceException {
        if (!enrollmentRepo.deleteById(enrollmentId)) {
            throw new ValidationException("Enrollment record #" + enrollmentId + " does not exist.");
        }
    }

    public List<Enrollment> getAllEnrollments() throws DataPersistenceException {
        return enrollmentRepo.findAll();
    }

    public List<Enrollment> getEnrollmentsForStudent(String studentId) throws DataPersistenceException {
        return enrollmentRepo.findByStudentId(studentId);
    }

    public double computeCumulativeGpa(String studentId) throws StudentNotFoundException, DataPersistenceException {
        Student student = getStudentWithEnrollments(studentId);
        return gpaCalculator.computeCumulativeGpa(student.getEnrollments());
    }

    /**
     * Generates a formatted official transcript report for a student.
     */
    public String generateTranscript(String studentId) throws StudentNotFoundException, DataPersistenceException {
        Student student = getStudentWithEnrollments(studentId);
        List<Enrollment> enrollments = student.getEnrollments();
        double cumulativeGpa = gpaCalculator.computeCumulativeGpa(enrollments);
        int earnedCredits = gpaCalculator.computeEarnedCredits(enrollments, student.getPassingGrade());
        String standing = student.computeAcademicStanding(cumulativeGpa);

        StringBuilder sb = new StringBuilder();
        String line = "========================================================================\n";
        sb.append(line);
        sb.append("                       OFFICIAL ACADEMIC TRANSCRIPT                     \n");
        sb.append(line);
        sb.append(String.format("Student ID   : %s%n", student.getStudentId()));
        sb.append(String.format("Full Name    : %s%n", student.getFullName()));
        sb.append(String.format("Email        : %s%n", student.getEmail()));
        sb.append(String.format("Level        : %s (Passing Grade: %.1f)%n", student.getRoleDescription(), student.getPassingGrade()));
        sb.append(String.format("Program      : %s | Year %d%n", student.getProgram(), student.getYearLevel()));
        sb.append(String.format("Generated    : %s%n", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));
        sb.append(line);

        if (enrollments.isEmpty()) {
            sb.append("No course enrollments recorded yet.\n");
        } else {
            Map<String, List<Enrollment>> bySemester = new LinkedHashMap<>();
            for (Enrollment e : enrollments) {
                bySemester.computeIfAbsent(e.getSemester(), k -> new java.util.ArrayList<>()).add(e);
            }

            for (Map.Entry<String, List<Enrollment>> entry : bySemester.entrySet()) {
                String sem = entry.getKey();
                List<Enrollment> semList = entry.getValue();
                sb.append(String.format("%nSemester: %s%n", sem));
                sb.append(String.format("%-10s %-24s %5s %8s %6s %-12s %8s%n",
                        "Code", "Course Title", "Units", "Numeric", "CHED", "Remark", "Status"));
                sb.append("------------------------------------------------------------------------------\n");

                for (Enrollment e : semList) {
                    String title = e.getCourse().getTitle();
                    if (title.length() > 24) {
                        title = title.substring(0, 21) + "...";
                    }
                    String numericStr = e.hasGrade() ? String.format("%.2f", e.getNumericGrade()) : "N/A";
                    String chedStr = e.hasGrade() ? String.format("%.2f", e.getGradePoints()) : "N/A";
                    String status = !e.hasGrade() ? "PENDING"
                            : (e.isPassing(student.getPassingGrade()) ? "PASSED" : "FAILED");

                    sb.append(String.format("%-10s %-24s %5d %8s %6s %-12s %8s%n",
                            e.getCourse().getCourseCode(),
                            title,
                            e.getCourse().getCredits(),
                            numericStr,
                            chedStr,
                            e.getLetterGrade(),
                            status));
                }
                double semGpa = gpaCalculator.computeSemesterGpa(enrollments, sem);
                sb.append(String.format("Semester GWA: %.2f%n", semGpa));
            }
        }

        sb.append("\n").append(line);
        sb.append(String.format("Cumulative GWA   : %.2f (PH CHED Scale: 1.00 Highest, 3.00 Passing, 5.00 Failed)%n", cumulativeGpa));
        sb.append(String.format("Earned Credits   : %d%n", earnedCredits));
        sb.append(String.format("Academic Standing: %s%n", standing));
        sb.append(line);
        return sb.toString();
    }

    /**
     * Exports a student's transcript report to a UTF-8 text file.
     */
    public Path exportTranscriptToFile(String studentId, Path targetFile)
            throws StudentNotFoundException, DataPersistenceException, IOException {
        String report = generateTranscript(studentId);
        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }
        Files.writeString(targetFile, report, StandardCharsets.UTF_8);
        return targetFile;
    }

    /**
     * Exports a student's official transcript report to a styled PDF file using pure Java.
     */
    public Path exportTranscriptToPdf(String studentId, Path targetPdfFile)
            throws StudentNotFoundException, DataPersistenceException, IOException {
        Student student = getStudentWithEnrollments(studentId);
        List<Enrollment> enrollments = student.getEnrollments();
        double cumulativeGpa = gpaCalculator.computeCumulativeGpa(enrollments);
        int earnedCredits = gpaCalculator.computeEarnedCredits(enrollments, student.getPassingGrade());
        String standing = student.computeAcademicStanding(cumulativeGpa);

        return SimplePdfExporter.writeTranscriptPdf(
                student, enrollments, cumulativeGpa, earnedCredits, standing, gpaCalculator, targetPdfFile);
    }

    private void validateStudent(Student student) throws ValidationException {
        if (student == null) {
            throw new ValidationException("Student cannot be null.");
        }
        if (isBlank(student.getStudentId())) {
            throw new ValidationException("Student ID is required.");
        }
        if (isBlank(student.getFullName())) {
            throw new ValidationException("Full name is required.");
        }
        if (isBlank(student.getEmail()) || !EMAIL_PATTERN.matcher(student.getEmail().trim()).matches()) {
            throw new ValidationException("Please enter a valid email address.");
        }
        if (isBlank(student.getProgram())) {
            throw new ValidationException("Academic program is required.");
        }
        if (student.getYearLevel() < 1 || student.getYearLevel() > 6) {
            throw new ValidationException("Year level must be between 1 and 6.");
        }
    }

    private void validateCourse(Course course) throws ValidationException {
        if (course == null) {
            throw new ValidationException("Course cannot be null.");
        }
        if (isBlank(course.getCourseCode())) {
            throw new ValidationException("Course code is required.");
        }
        if (isBlank(course.getTitle())) {
            throw new ValidationException("Course title is required.");
        }
        if (course.getCredits() < 1 || course.getCredits() > 12) {
            throw new ValidationException("Course credits must be between 1 and 12.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
