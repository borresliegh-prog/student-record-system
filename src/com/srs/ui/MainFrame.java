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
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Main Java Swing GUI for the Student Record System.
 * Provides a clean, offline-ready interface with tabs for Students,
 * Courses, Enrollments & Grades, and Official PDF Transcript Reports.
 */
public class MainFrame extends JFrame {
    private static final Color HEADER_BG = new Color(30, 41, 59);       // Slate Navy
    private static final Color PAGE_BG = new Color(248, 250, 252);      // Soft Off-White
    private static final Color PRIMARY_BTN = new Color(37, 99, 235);    // Royal Blue
    private static final Color DANGER_BTN = new Color(220, 38, 38);     // Crimson Red
    private static final Color NEUTRAL_BTN = new Color(71, 85, 105);    // Slate Gray
    private static final Color TABLE_ALT_ROW = new Color(241, 245, 249);
    private static final Font UI_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font UI_BOLD = new Font("Segoe UI", Font.BOLD, 13);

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
    private JComboBox<String> cmbSemester;
    private JTextField txtNumericGrade;

    // Transcript tab components
    private JComboBox<String> cmbTranscriptStudent;
    private JTextArea txtTranscriptArea;

    // Backing lists for searchable dropdowns
    private final java.util.List<String> allStudentLabels = new java.util.ArrayList<>();
    private final java.util.List<String> allCourseLabels = new java.util.ArrayList<>();

    public MainFrame(StudentRecordService service) {
        this.service = service;
        setTitle("Student Record System — Offline GPA & Transcript Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 700);
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());

        initUI();
        refreshAllData();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);

        // Top Header Banner
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEADER_BG);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Student Record System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Enrollments  |  Grades & GPA Computation  |  Official PDF Transcripts (Offline SQLite)");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(203, 213, 225));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);
        titleStack.add(title);
        titleStack.add(subtitle);
        header.add(titleStack, BorderLayout.WEST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UI_BOLD);
        tabs.setBackground(PAGE_BG);
        tabs.addTab("Students", createStudentsPanel());
        tabs.addTab("Courses", createCoursesPanel());
        tabs.addTab("Enrollments & Grades", createEnrollmentPanel());
        tabs.addTab("Transcript & GPA Report", createTranscriptPanel());

        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PAGE_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        searchPanel.setOpaque(false);
        JLabel lblSearch = new JLabel("Search (ID / Name / Program):");
        lblSearch.setFont(UI_FONT);
        txtStudentSearch = new JTextField(24);
        txtStudentSearch.setFont(UI_FONT);
        JButton btnSearch = createStyledButton("Filter", PRIMARY_BTN);
        JButton btnClearSearch = createStyledButton("Show All", NEUTRAL_BTN);
        btnSearch.addActionListener(e -> refreshStudentTable(txtStudentSearch.getText().trim()));
        btnClearSearch.addActionListener(e -> {
            txtStudentSearch.setText("");
            refreshStudentTable("");
        });
        searchPanel.add(lblSearch);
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
        studentTable = createStyledTable(studentTableModel);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() >= 0) {
                populateStudentFormFromSelection();
            }
        });
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        // Bottom form
        JPanel formContainer = new JPanel(new BorderLayout(8, 8));
        formContainer.setOpaque(false);
        formContainer.setBorder(BorderFactory.createTitledBorder("Student Details"));

        JPanel form = new JPanel(new GridLayout(3, 4, 8, 8));
        form.setOpaque(false);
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

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btnPanel.setOpaque(false);
        JButton btnAdd = createStyledButton("Add Student", PRIMARY_BTN);
        JButton btnUpdate = createStyledButton("Update Selected", NEUTRAL_BTN);
        JButton btnDelete = createStyledButton("Delete Selected", DANGER_BTN);
        JButton btnClear = createStyledButton("Clear Form", NEUTRAL_BTN);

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
        panel.setBackground(PAGE_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        courseTableModel = new DefaultTableModel(new String[]{"Course Code", "Course Title", "Credits"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        courseTable = createStyledTable(courseTableModel);
        panel.add(new JScrollPane(courseTable), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(8, 8));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createTitledBorder("Add / Manage Courses"));

        JPanel form = new JPanel(new GridLayout(1, 6, 8, 8));
        form.setOpaque(false);
        txtCourseCode = new JTextField();
        txtCourseTitle = new JTextField();
        spnCourseCredits = new JSpinner(new SpinnerNumberModel(3, 1, 12, 1));

        form.add(new JLabel("Course Code:"));
        form.add(txtCourseCode);
        form.add(new JLabel("Course Title:"));
        form.add(txtCourseTitle);
        form.add(new JLabel("Credits:"));
        form.add(spnCourseCredits);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        btns.setOpaque(false);
        JButton btnAddCourse = createStyledButton("Add Course", PRIMARY_BTN);
        JButton btnDeleteCourse = createStyledButton("Delete Selected", DANGER_BTN);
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
        panel.setBackground(PAGE_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        // Top enrollment form
        JPanel enrollPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        enrollPanel.setOpaque(false);
        enrollPanel.setBorder(BorderFactory.createTitledBorder("Enroll Student in Course (Type in dropdown to search)"));
        cmbEnrollStudent = createSearchableComboBox(allStudentLabels);
        cmbEnrollCourse = createSearchableComboBox(allCourseLabels);
        cmbSemester = new JComboBox<>(new String[]{
                "2026 - 1st Semester",
                "2026 - 2nd Semester",
                "2026 - 3rd Term (Trimester)",
                "2026 - 4th Term (Quarter)",
                "2026 - Midyear / Summer"
        });
        cmbSemester.setEditable(true);
        JButton btnEnroll = createStyledButton("Enroll Student", PRIMARY_BTN);
        btnEnroll.addActionListener(e -> handleEnroll());

        enrollPanel.add(new JLabel("Student:"));
        enrollPanel.add(cmbEnrollStudent);
        enrollPanel.add(new JLabel("Course:"));
        enrollPanel.add(cmbEnrollCourse);
        enrollPanel.add(new JLabel("Semester:"));
        enrollPanel.add(cmbSemester);
        enrollPanel.add(btnEnroll);
        panel.add(enrollPanel, BorderLayout.NORTH);

        // Center table
        enrollmentTableModel = new DefaultTableModel(
                new String[]{"ID", "Student ID", "Course", "Title", "Credits", "Semester", "Numeric", "Remark", "CHED (1.0-5.0)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        enrollmentTable = createStyledTable(enrollmentTableModel);
        panel.add(new JScrollPane(enrollmentTable), BorderLayout.CENTER);

        // Bottom grade entry
        JPanel gradePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        gradePanel.setOpaque(false);
        gradePanel.setBorder(BorderFactory.createTitledBorder("Record / Update Grade (Select a row above)"));
        txtNumericGrade = new JTextField(8);
        JButton btnRecordGrade = createStyledButton("Save Grade (0-100)", PRIMARY_BTN);
        JButton btnDropEnrollment = createStyledButton("Drop Selected", DANGER_BTN);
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
        panel.setBackground(PAGE_BG);
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        top.setOpaque(false);
        cmbTranscriptStudent = createSearchableComboBox(allStudentLabels);
        JButton btnGenerate = createStyledButton("Generate Transcript", PRIMARY_BTN);
        JButton btnExportPdf = createStyledButton("Export to PDF", NEUTRAL_BTN);
        btnGenerate.addActionListener(e -> handleGenerateTranscript());
        btnExportPdf.addActionListener(e -> handleExportTranscriptPdf());

        top.add(new JLabel("Select Student:"));
        top.add(cmbTranscriptStudent);
        top.add(btnGenerate);
        top.add(btnExportPdf);
        panel.add(top, BorderLayout.NORTH);

        txtTranscriptArea = new JTextArea();
        txtTranscriptArea.setEditable(false);
        txtTranscriptArea.setBackground(Color.WHITE);
        txtTranscriptArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        txtTranscriptArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        panel.add(new JScrollPane(txtTranscriptArea), BorderLayout.CENTER);
        return panel;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFont(UI_FONT);
        table.setRowHeight(26);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(UI_BOLD);
        header.setBackground(new Color(226, 232, 240));
        header.setForeground(HEADER_BG);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSelected,
                                                           boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    c.setForeground(new Color(15, 23, 42));
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
        return table;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(UI_BOLD);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(HEADER_BG);
        g.fillRoundRect(2, 2, 60, 60, 14, 14);
        g.setColor(PRIMARY_BTN);
        g.fillRoundRect(10, 12, 44, 40, 8, 8);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g.drawString("SR", 19, 39);
        g.dispose();
        return img;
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
        String studentVal = getComboText(cmbEnrollStudent);
        String courseVal = getComboText(cmbEnrollCourse);
        if (studentVal.isEmpty() || courseVal.isEmpty()) {
            showError("Please select or type a valid student and course.");
            return;
        }
        String studentId = extractCode(studentVal);
        String courseCode = extractCode(courseVal);
        String semester = getComboText(cmbSemester);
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
        String studentVal = getComboText(cmbTranscriptStudent);
        if (studentVal.isEmpty()) {
            showError("No student selected.");
            return;
        }
        String studentId = extractCode(studentVal);
        try {
            String transcript = service.generateTranscript(studentId);
            txtTranscriptArea.setText(transcript);
            txtTranscriptArea.setCaretPosition(0);
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleExportTranscriptPdf() {
        String studentVal = getComboText(cmbTranscriptStudent);
        if (studentVal.isEmpty()) {
            showError("No student selected.");
            return;
        }
        String studentId = extractCode(studentVal);
        Path target = Path.of("exports", "transcript_" + studentId + ".pdf");
        try {
            Path saved = service.exportTranscriptToPdf(studentId, target);
            handleGenerateTranscript();
            showInfo("PDF Transcript saved to:\n" + saved.toAbsolutePath());
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(saved.toFile());
            }
        } catch (StudentRecordException | IOException ex) {
            showError("Failed to export PDF transcript: " + ex.getMessage());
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
            allStudentLabels.clear();
            for (Student s : service.getAllStudents()) {
                allStudentLabels.add(s.getStudentId() + " - " + s.getFullName());
            }
            populateCombo(cmbEnrollStudent, allStudentLabels);
            populateCombo(cmbTranscriptStudent, allStudentLabels);

            allCourseLabels.clear();
            for (Course c : service.getAllCourses()) {
                allCourseLabels.add(c.getCourseCode() + " - " + c.getTitle());
            }
            populateCombo(cmbEnrollCourse, allCourseLabels);
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private JComboBox<String> createSearchableComboBox(java.util.List<String> backingList) {
        JComboBox<String> combo = new JComboBox<>();
        combo.setEditable(true);
        combo.setPreferredSize(new Dimension(220, 28));
        JTextField editor = (JTextField) combo.getEditor().getEditorComponent();
        editor.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                int code = e.getKeyCode();
                if (code == java.awt.event.KeyEvent.VK_UP || code == java.awt.event.KeyEvent.VK_DOWN
                        || code == java.awt.event.KeyEvent.VK_ENTER || code == java.awt.event.KeyEvent.VK_ESCAPE) {
                    return;
                }
                SwingUtilities.invokeLater(() -> filterComboBox(combo, backingList, editor.getText()));
            }
        });
        return combo;
    }

    private void filterComboBox(JComboBox<String> combo, java.util.List<String> backingList, String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String item : backingList) {
            if (q.isEmpty() || item.toLowerCase().contains(q)) {
                model.addElement(item);
            }
        }
        combo.setModel(model);
        combo.getEditor().setItem(query);
        if (model.getSize() > 0 && !q.isEmpty()) {
            combo.showPopup();
        } else {
            combo.hidePopup();
        }
    }

    private void populateCombo(JComboBox<String> combo, java.util.List<String> items) {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String item : items) {
            model.addElement(item);
        }
        combo.setModel(model);
        if (model.getSize() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    private String getComboText(JComboBox<String> combo) {
        Object val = combo.isEditable() ? combo.getEditor().getItem() : combo.getSelectedItem();
        return val == null ? "" : val.toString().trim();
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
