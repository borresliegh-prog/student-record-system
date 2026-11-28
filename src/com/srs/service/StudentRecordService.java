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

    /**
     * Soft-deletes (archives) or restores a student without destroying historical TOR records.
     */
    public String toggleStudentArchive(String studentId) throws StudentNotFoundException, DataPersistenceException {
        Student student = studentRepo.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException("Student not found: " + studentId));
        String nextStatus = student.isActive() ? "ARCHIVED" : "ACTIVE";
        student.setStatus(nextStatus);
        studentRepo.update(student);
        return nextStatus;
    }

    /**
     * Batch-promotes all ACTIVE students in Good Standing / Dean's List / Distinction
     * (and below year 5) to the next year level. Skips Academic Probation and Archived students.
     *
     * @return number of students promoted
     */
    public int promoteEligibleStudents() throws StudentNotFoundException, DataPersistenceException {
        int promoted = 0;
        for (Student s : studentRepo.findAll()) {
            if (!s.isActive() || s.getYearLevel() >= 5) {
                continue;
            }
            double gwa = computeCumulativeGpa(s.getStudentId());
            String standing = s.computeAcademicStanding(gwa);
            if (!"Academic Probation".equals(standing)) {
                s.setYearLevel(s.getYearLevel() + 1);
                studentRepo.update(s);
                promoted++;
            }
        }
        return promoted;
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
        enrollmentRepo.updateGrade(enrollmentId, rounded, Enrollment.STATUS_REGULAR);
    }

    /**
     * Marks an enrollment as INC (Incomplete) or DRP (Dropped) without pulling down GWA.
     */
    public void markGradeStatus(int enrollmentId, String gradeStatus)
            throws ValidationException, DataPersistenceException {
        if (!Enrollment.STATUS_INC.equalsIgnoreCase(gradeStatus)
                && !Enrollment.STATUS_DRP.equalsIgnoreCase(gradeStatus)) {
            throw new ValidationException("Invalid status. Use INC or DRP.");
        }
        if (enrollmentRepo.findById(enrollmentId).isEmpty()) {
            throw new ValidationException("Enrollment record #" + enrollmentId + " does not exist.");
        }
        enrollmentRepo.updateGrade(enrollmentId, null, gradeStatus.toUpperCase());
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
                    String status = !Enrollment.STATUS_REGULAR.equalsIgnoreCase(e.getGradeStatus())
                            ? e.getGradeStatus()
                            : (!e.hasGrade() ? "PENDING" : (e.isPassing(student.getPassingGrade()) ? "PASSED" : "FAILED"));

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
     * Generates a styled HTML version of the official transcript for Swing JEditorPane preview.
     */
    public String generateTranscriptHtml(String studentId) throws StudentNotFoundException, DataPersistenceException {
        Student student = getStudentWithEnrollments(studentId);
        List<Enrollment> enrollments = student.getEnrollments();
        double cumulativeGpa = gpaCalculator.computeCumulativeGpa(enrollments);
        int earnedCredits = gpaCalculator.computeEarnedCredits(enrollments, student.getPassingGrade());
        String standing = student.computeAcademicStanding(cumulativeGpa);
        String issued = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        StringBuilder html = new StringBuilder();
        html.append("<html><body style='font-family:Poppins,Segoe UI,sans-serif; margin:16px; color:#0F172A; background:#FFFFFF;'>");
        html.append("<div style='background:#0F172A; color:#FFFFFF; padding:14px 18px;'>");
        html.append("<div style='font-size:15px; font-weight:bold;'>OFFICIAL ACADEMIC TRANSCRIPT OF RECORDS</div>");
        html.append("<div style='font-size:10px; color:#CBD5E1; margin-top:2px;'>Office of the University Registrar &nbsp;|&nbsp; Student Record System &nbsp;|&nbsp; 1.00 - 5.00 Scale</div>");
        html.append("</div>");

        html.append("<table width='100%' cellpadding='6' cellspacing='0' style='background:#F8FAFC; border:1px solid #E2E8F0; margin-top:12px; font-size:11px;'>");
        html.append("<tr><td><b>Student ID:</b> ").append(esc(student.getStudentId())).append("</td>")
            .append("<td><b>Program:</b> ").append(esc(student.getProgram())).append("</td></tr>");
        html.append("<tr><td><b>Full Name:</b> ").append(esc(student.getFullName())).append("</td>")
            .append("<td><b>Year / Level:</b> Year ").append(student.getYearLevel()).append(" (").append(esc(student.getStudentType())).append(")</td></tr>");
        html.append("<tr><td><b>Email:</b> ").append(esc(student.getEmail())).append("</td>")
            .append("<td><b>Date Issued:</b> ").append(issued).append("</td></tr>");
        html.append("</table>");

        if (enrollments.isEmpty()) {
            html.append("<p style='margin-top:16px; color:#64748B;'>No course enrollments recorded yet.</p>");
        } else {
            Map<String, List<Enrollment>> bySemester = new LinkedHashMap<>();
            for (Enrollment e : enrollments) {
                bySemester.computeIfAbsent(e.getSemester(), k -> new java.util.ArrayList<>()).add(e);
            }

            for (Map.Entry<String, List<Enrollment>> entry : bySemester.entrySet()) {
                String sem = entry.getKey();
                List<Enrollment> semList = entry.getValue();
                html.append("<div style='background:#1E3A8A; color:#FFFFFF; padding:6px 10px; font-size:11px; font-weight:bold; margin-top:14px;'>TERM: ")
                    .append(esc(sem)).append("</div>");
                html.append("<table width='100%' cellpadding='6' cellspacing='0' style='border-collapse:collapse; border:1px solid #CBD5E1; font-size:11px;'>");
                html.append("<tr style='background:#F1F5F9; color:#334155;'>")
                    .append("<th align='left'>Code</th><th align='left'>Course Title</th><th align='center'>Units</th>")
                    .append("<th align='center'>Final %</th><th align='center'>CHED</th><th align='left'>Remark</th><th align='center'>Status</th></tr>");

                for (int i = 0; i < semList.size(); i++) {
                    Enrollment e = semList.get(i);
                    String bg = (i % 2 == 1) ? "#F8FAFC" : "#FFFFFF";
                    String numericStr = e.hasGrade() ? String.format("%.2f", e.getNumericGrade()) : "N/A";
                    String chedStr = e.hasGrade() ? String.format("%.2f", e.getGradePoints()) : "N/A";
                    String status = !Enrollment.STATUS_REGULAR.equalsIgnoreCase(e.getGradeStatus())
                            ? e.getGradeStatus()
                            : (!e.hasGrade() ? "PENDING" : (e.isPassing(student.getPassingGrade()) ? "PASSED" : "FAILED"));
                    String statusColor = "PASSED".equals(status) ? "#059669" : ("FAILED".equals(status) ? "#DC2626" : "#64748B");

                    html.append("<tr style='background:").append(bg).append("; border-top:1px solid #E2E8F0;'>")
                        .append("<td><b>").append(esc(e.getCourse().getCourseCode())).append("</b></td>")
                        .append("<td>").append(esc(e.getCourse().getTitle())).append("</td>")
                        .append("<td align='center'>").append(e.getCourse().getCredits()).append("</td>")
                        .append("<td align='center'>").append(numericStr).append("</td>")
                        .append("<td align='center' style='color:#2563EB;'><b>").append(chedStr).append("</b></td>")
                        .append("<td>").append(esc(e.getLetterGrade())).append("</td>")
                        .append("<td align='center' style='color:").append(statusColor).append(";'><b>").append(status).append("</b></td>")
                        .append("</tr>");
                }
                double semGpa = gpaCalculator.computeSemesterGpa(enrollments, sem);
                html.append("<tr style='background:#F1F5F9;'><td colspan='7' align='right'><b>Semester GWA: ")
                    .append(String.format("%.2f", semGpa)).append("</b></td></tr>");
                html.append("</table>");
            }
        }

        html.append("<table width='100%' cellpadding='10' cellspacing='0' style='background:#EFF6FF; border:1px solid #93C5FD; margin-top:16px; font-size:12px;'>");
        html.append("<tr><td><b>Cumulative GWA:</b> ").append(String.format("%.2f", cumulativeGpa)).append("</td>")
            .append("<td><b>Earned Credits:</b> ").append(earnedCredits).append("</td>")
            .append("<td style='color:#1E3A8A;'><b>Academic Standing:</b> ").append(esc(standing)).append("</td></tr>");
        html.append("</table></body></html>");
        return html.toString();
    }

    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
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
