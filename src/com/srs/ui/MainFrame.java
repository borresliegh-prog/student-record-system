package com.srs.ui;

import com.srs.exception.StudentRecordException;
import com.srs.model.Course;
import com.srs.model.Enrollment;
import com.srs.model.GraduateStudent;
import com.srs.model.Student;
import com.srs.model.UndergraduateStudent;
import com.srs.service.StudentRecordService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Main Java Swing GUI for the Student Record System.
 * Provides tabs for Students, Courses, Enrollments & Grades, and Transcript Reports.
 */
public class MainFrame extends JFrame {
    private final StudentRecordService service;

    // Students tab components
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private JTextField txtStudentId;
    private JTextField txtStudentName;
    private JTextField txtStudentEmail;
    private JTextField txtStudentProgram;
    private JSpinner spnYearLevel;
    private JComboBox<String> cmbStudentType;
    private JTextField txtStudentSearch;

    // Courses tab components
    private DefaultTableModel courseTableModel;
    private JTable courseTable;
    private JTextField txtCourseCode;
    private JTextField txtCourseTitle;
    private JSpinner spnCourseCredits;

    // Enrollment & Grades tab components
    private DefaultTableModel enrollmentTableModel;
    private JTable enrollmentTable;
    private JComboBox<String> cmbEnrollStudent;
    private JComboBox<String> cmbEnrollCourse;
    private JTextField txtSemester;
    private JTextField txtNumericGrade;

    // Transcript tab components
    private JComboBox<String> cmbTranscriptStudent;
    private JTextArea txtTranscriptArea;

    public MainFrame(StudentRecordService service) {
        this.service = service;
        setTitle("Student Record System — GPA & Transcript Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 660);
        setLocationRelativeTo(null);

        initUI();
        refreshAllData();
    }

    private void initUI() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabs.addTab("Students", createStudentsPanel());
        tabs.addTab("Courses", createCoursesPanel());
        tabs.addTab("Enrollments & Grades", createEnrollmentPanel());
        tabs.addTab("Transcript & GPA Report", createTranscriptPanel());

        setContentPane(tabs);
    }

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search (ID / Name / Program):"));
        txtStudentSearch = new JTextField(24);
        JButton btnSearch = new JButton("Filter");
        JButton btnClearSearch = new JButton("Show All");
        btnSearch.addActionListener(e -> refreshStudentTable(txtStudentSearch.getText().trim()));
        btnClearSearch.addActionListener(e -> {
            txtStudentSearch.setText("");
            refreshStudentTable("");
        });
        searchPanel.add(txtStudentSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClearSearch);
        panel.add(searchPanel, BorderLayout.NORTH);

        // Center table
        studentTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Email", "Program", "Year", "Level"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(studentTableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() >= 0) {
                populateStudentFormFromSelection();
            }
        });
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // Bottom form
        JPanel formContainer = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        txtStudentId = new JTextField();
        txtStudentName = new JTextField();
        txtStudentEmail = new JTextField();
        txtStudentProgram = new JTextField();
        spnYearLevel = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));
        cmbStudentType = new JComboBox<>(new String[]{UndergraduateStudent.TYPE, GraduateStudent.TYPE});

        form.add(new JLabel("Student ID:"));
        form.add(txtStudentId);
        form.add(new JLabel("Full Name:"));
        form.add(txtStudentName);
        form.add(new JLabel("Email:"));
        form.add(txtStudentEmail);
        form.add(new JLabel("Program:"));
        form.add(txtStudentProgram);
        form.add(new JLabel("Year Level:"));
        form.add(spnYearLevel);
        form.add(new JLabel("Student Level:"));
        form.add(cmbStudentType);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAdd = new JButton("Add Student");
        JButton btnUpdate = new JButton("Update Selected");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnClear = new JButton("Clear Form");

        btnAdd.addActionListener(e -> handleAddStudent());
        btnUpdate.addActionListener(e -> handleUpdateStudent());
        btnDelete.addActionListener(e -> handleDeleteStudent());
        btnClear.addActionListener(e -> clearStudentForm());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        formContainer.add(form, BorderLayout.CENTER);
        formContainer.add(btnPanel, BorderLayout.SOUTH);
        panel.add(formContainer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        courseTableModel = new DefaultTableModel(new String[]{"Course Code", "Course Title", "Credits"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        courseTable = new JTable(courseTableModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridLayout(1, 6, 8, 8));
        txtCourseCode = new JTextField();
        txtCourseTitle = new JTextField();
        spnCourseCredits = new JSpinner(new SpinnerNumberModel(3, 1, 12, 1));

        form.add(new JLabel("Course Code:"));
        form.add(txtCourseCode);
        form.add(new JLabel("Course Title:"));
        form.add(txtCourseTitle);
        form.add(new JLabel("Credits:"));
        form.add(spnCourseCredits);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAddCourse = new JButton("Add Course");
        JButton btnDeleteCourse = new JButton("Delete Selected");
        btnAddCourse.addActionListener(e -> handleAddCourse());
        btnDeleteCourse.addActionListener(e -> handleDeleteCourse());
        btns.add(btnAddCourse);
        btns.add(btnDeleteCourse);

        bottom.add(form, BorderLayout.CENTER);
        bottom.add(btns, BorderLayout.SOUTH);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top enrollment form
        JPanel enrollPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        enrollPanel.setBorder(BorderFactory.createTitledBorder("Enroll Student in Course"));
        cmbEnrollStudent = new JComboBox<>();
        cmbEnrollCourse = new JComboBox<>();
        txtSemester = new JTextField("2026-1st Sem", 12);
        JButton btnEnroll = new JButton("Enroll");
        btnEnroll.addActionListener(e -> handleEnroll());

        enrollPanel.add(new JLabel("Student:"));
        enrollPanel.add(cmbEnrollStudent);
        enrollPanel.add(new JLabel("Course:"));
        enrollPanel.add(cmbEnrollCourse);
        enrollPanel.add(new JLabel("Semester:"));
        enrollPanel.add(txtSemester);
        enrollPanel.add(btnEnroll);
        panel.add(enrollPanel, BorderLayout.NORTH);

        // Center table
        enrollmentTableModel = new DefaultTableModel(
                new String[]{"ID", "Student ID", "Course", "Title", "Credits", "Semester", "Numeric", "Letter", "Pts"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        enrollmentTable = new JTable(enrollmentTableModel);
        enrollmentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);

        // Bottom grade entry
        JPanel gradePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        gradePanel.setBorder(BorderFactory.createTitledBorder("Record / Update Grade (Select a row above)"));
        txtNumericGrade = new JTextField(8);
        JButton btnRecordGrade = new JButton("Save Grade (0-100)");
        JButton btnDropEnrollment = new JButton("Drop Selected");
        btnRecordGrade.addActionListener(e -> handleRecordGrade());
        btnDropEnrollment.addActionListener(e -> handleDropEnrollment());

        gradePanel.add(new JLabel("Numeric Grade:"));
        gradePanel.add(txtNumericGrade);
        gradePanel.add(btnRecordGrade);
        gradePanel.add(btnDropEnrollment);
        panel.add(gradePanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createTranscriptPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cmbTranscriptStudent = new JComboBox<>();
        JButton btnGenerate = new JButton("Generate Transcript");
        JButton btnExport = new JButton("Export to .txt");
        btnGenerate.addActionListener(e -> handleGenerateTranscript());
        btnExport.addActionListener(e -> handleExportTranscript());

        top.add(new JLabel("Select Student:"));
        top.add(cmbTranscriptStudent);
        top.add(btnGenerate);
        top.add(btnExport);
        panel.add(top, BorderLayout.NORTH);

        txtTranscriptArea = new JTextArea();
        txtTranscriptArea.setEditable(false);
        txtTranscriptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        panel.add(new JScrollPane(txtTranscriptArea), BorderLayout.CENTER);
        return panel;
    }

    private void handleAddStudent() {
        try {
            Student student = buildStudentFromForm();
            service.registerStudent(student);
            clearStudentForm();
            refreshAllData();
            showInfo("Student registered successfully.");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateStudent() {
        try {
            Student student = buildStudentFromForm();
            service.updateStudent(student);
            refreshAllData();
            showInfo("Student updated successfully.");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a student row to delete.");
            return;
        }
        String studentId = (String) studentTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete student " + studentId + " and all their enrollments?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteStudent(studentId);
                clearStudentForm();
                refreshAllData();
                showInfo("Student deleted.");
            } catch (StudentRecordException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleAddCourse() {
        try {
            String code = txtCourseCode.getText().trim().toUpperCase();
            String title = txtCourseTitle.getText().trim();
            int credits = (Integer) spnCourseCredits.getValue();
            service.addCourse(new Course(code, title, credits));
            txtCourseCode.setText("");
            txtCourseTitle.setText("");
            refreshAllData();
            showInfo("Course added successfully.");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDeleteCourse() {
        int row = courseTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a course row to delete.");
            return;
        }
        String code = (String) courseTableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete course " + code + "?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                service.deleteCourse(code);
                refreshAllData();
                showInfo("Course deleted.");
            } catch (StudentRecordException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void handleEnroll() {
        if (cmbEnrollStudent.getSelectedItem() == null || cmbEnrollCourse.getSelectedItem() == null) {
            showError("Please ensure at least one student and one course exist.");
            return;
        }
        String studentId = extractCode((String) cmbEnrollStudent.getSelectedItem());
        String courseCode = extractCode((String) cmbEnrollCourse.getSelectedItem());
        String semester = txtSemester.getText().trim();
        try {
            service.enrollStudent(studentId, courseCode, semester);
            refreshAllData();
            showInfo("Student enrolled in " + courseCode + ".");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleRecordGrade() {
        int row = enrollmentTable.getSelectedRow();
        if (row < 0) {
            showError("Please select an enrollment row first.");
            return;
        }
        int enrollmentId = (Integer) enrollmentTableModel.getValueAt(row, 0);
        try {
            double grade = Double.parseDouble(txtNumericGrade.getText().trim());
            service.recordGrade(enrollmentId, grade);
            txtNumericGrade.setText("");
            refreshAllData();
            showInfo("Grade saved and GPA updated.");
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric grade (0 to 100).");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDropEnrollment() {
        int row = enrollmentTable.getSelectedRow();
        if (row < 0) {
            showError("Please select an enrollment row to drop.");
            return;
        }
        int enrollmentId = (Integer) enrollmentTableModel.getValueAt(row, 0);
        try {
            service.dropEnrollment(enrollmentId);
            refreshAllData();
            showInfo("Enrollment dropped.");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleGenerateTranscript() {
        if (cmbTranscriptStudent.getSelectedItem() == null) {
            showError("No student selected.");
            return;
        }
        String studentId = extractCode((String) cmbTranscriptStudent.getSelectedItem());
        try {
            String transcript = service.generateTranscript(studentId);
            txtTranscriptArea.setText(transcript);
            txtTranscriptArea.setCaretPosition(0);
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleExportTranscript() {
        if (cmbTranscriptStudent.getSelectedItem() == null) {
            showError("No student selected.");
            return;
        }
        String studentId = extractCode((String) cmbTranscriptStudent.getSelectedItem());
        Path target = Path.of("exports", "transcript_" + studentId + ".txt");
        try {
            Path saved = service.exportTranscriptToFile(studentId, target);
            handleGenerateTranscript();
            showInfo("Transcript exported to: " + saved.toAbsolutePath());
        } catch (StudentRecordException | IOException ex) {
            showError("Failed to export transcript: " + ex.getMessage());
        }
    }

    private Student buildStudentFromForm() {
        String id = txtStudentId.getText().trim();
        String name = txtStudentName.getText().trim();
        String email = txtStudentEmail.getText().trim();
        String program = txtStudentProgram.getText().trim();
        int year = (Integer) spnYearLevel.getValue();
        String type = (String) cmbStudentType.getSelectedItem();

        if (GraduateStudent.TYPE.equals(type)) {
            return new GraduateStudent(id, name, email, program, year);
        }
        return new UndergraduateStudent(id, name, email, program, year);
    }

    private void populateStudentFormFromSelection() {
        int row = studentTable.getSelectedRow();
        if (row < 0) return;
        txtStudentId.setText((String) studentTableModel.getValueAt(row, 0));
        txtStudentName.setText((String) studentTableModel.getValueAt(row, 1));
        txtStudentEmail.setText((String) studentTableModel.getValueAt(row, 2));
        txtStudentProgram.setText((String) studentTableModel.getValueAt(row, 3));
        spnYearLevel.setValue(studentTableModel.getValueAt(row, 4));
        cmbStudentType.setSelectedItem(studentTableModel.getValueAt(row, 5));
    }

    private void clearStudentForm() {
        txtStudentId.setText("");
        txtStudentName.setText("");
        txtStudentEmail.setText("");
        txtStudentProgram.setText("");
        spnYearLevel.setValue(1);
        cmbStudentType.setSelectedIndex(0);
        studentTable.clearSelection();
    }

    private void refreshAllData() {
        refreshStudentTable(txtStudentSearch != null ? txtStudentSearch.getText().trim() : "");
        refreshCourseTable();
        refreshEnrollmentTable();
        refreshCombos();
    }

    private void refreshStudentTable(String filter) {
        try {
            studentTableModel.setRowCount(0);
            String query = filter == null ? "" : filter.toLowerCase();
            for (Student s : service.getAllStudents()) {
                boolean matches = query.isEmpty()
                        || s.getStudentId().toLowerCase().contains(query)
                        || s.getFullName().toLowerCase().contains(query)
                        || s.getProgram().toLowerCase().contains(query);
                if (matches) {
                    studentTableModel.addRow(new Object[]{
                            s.getStudentId(), s.getFullName(), s.getEmail(),
                            s.getProgram(), s.getYearLevel(), s.getStudentType()
                    });
                }
            }
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshCourseTable() {
        try {
            courseTableModel.setRowCount(0);
            for (Course c : service.getAllCourses()) {
                courseTableModel.addRow(new Object[]{c.getCourseCode(), c.getTitle(), c.getCredits()});
            }
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshEnrollmentTable() {
        try {
            enrollmentTableModel.setRowCount(0);
            for (Enrollment e : service.getAllEnrollments()) {
                enrollmentTableModel.addRow(new Object[]{
                        e.getEnrollmentId(),
                        e.getStudentId(),
                        e.getCourse().getCourseCode(),
                        e.getCourse().getTitle(),
                        e.getCourse().getCredits(),
                        e.getSemester(),
                        e.hasGrade() ? String.format("%.2f", e.getNumericGrade()) : "N/A",
                        e.getLetterGrade(),
                        e.hasGrade() ? String.format("%.2f", e.getGradePoints()) : "N/A"
                });
            }
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshCombos() {
        try {
            cmbEnrollStudent.removeAllItems();
            cmbTranscriptStudent.removeAllItems();
            List<Student> students = service.getAllStudents();
            for (Student s : students) {
                String label = s.getStudentId() + " - " + s.getFullName();
                cmbEnrollStudent.addItem(label);
                cmbTranscriptStudent.addItem(label);
            }

            cmbEnrollCourse.removeAllItems();
            for (Course c : service.getAllCourses()) {
                cmbEnrollCourse.addItem(c.getCourseCode() + " - " + c.getTitle());
            }
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private String extractCode(String comboLabel) {
        int idx = comboLabel.indexOf(" - ");
        return idx > 0 ? comboLabel.substring(0, idx).trim() : comboLabel.trim();
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input / System Error", JOptionPane.ERROR_MESSAGE);
    }
}
