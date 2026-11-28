package com.srs.ui;

import com.srs.exception.StudentRecordException;
import com.srs.model.Course;
import com.srs.model.Enrollment;
import com.srs.model.GraduateStudent;
import com.srs.model.Student;
import com.srs.model.UndergraduateStudent;
import com.srs.repository.DatabaseManager;
import com.srs.service.StudentRecordService;
import com.srs.util.SearchUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Modern SaaS University Portal Swing GUI for the Student Record System.
 */
public class MainFrame extends JFrame {
    private static final String CARD_STUDENTS = "STUDENTS";
    private static final String CARD_COURSES = "COURSES";
    private static final String CARD_ENROLLMENTS = "ENROLLMENTS";
    private static final String CARD_TRANSCRIPT = "TRANSCRIPT";
    private static final String CARD_ADMIN = "ADMIN";
    private static final String CARD_SETTINGS = "SETTINGS";

    private final StudentRecordService service;
    private final DatabaseManager dbManager;
    private final CardLayout cardLayout = new CardLayout();
    private JPanel contentCards = new JPanel(cardLayout);
    private JLabel lblPageTitle;
    private JLabel lblPageSubtitle;

    private final List<NavButton> navButtons = new ArrayList<>();

    // Live SaaS KPI labels
    private JLabel lblKpiStudents;
    private JLabel lblKpiCourses;
    private JLabel lblKpiEnrollments;
    private JWindow activeToast;

    // Students tab components
    private DefaultTableModel studentTableModel;
    private JTable studentTable;
    private JTextField txtStudentId;
    private JTextField txtStudentName;
    private JTextField txtStudentEmail;
    private JComboBox<String> cmbStudentProgram;
    private JComboBox<String> cmbYearLevel;
    private JComboBox<String> cmbStudentType;
    private JTextField txtStudentSearch;

    // Courses tab components
    private DefaultTableModel courseTableModel;
    private JTable courseTable;
    private JTextField txtCourseSearch;
    private JTextField txtCourseCode;
    private JTextField txtCourseTitle;
    private int courseCreditsValue = 3;
    private JLabel lblCourseCredits;

    // Enrollment & Grades tab components
    private DefaultTableModel enrollmentTableModel;
    private JTable enrollmentTable;
    private JComboBox<String> cmbEnrollStudent;
    private JComboBox<String> cmbEnrollCourse;
    private JComboBox<String> cmbSemester;
    private JTextField txtEnrollmentSearch;
    private JTextField txtNumericGrade;
    private final List<Integer> displayedEnrollmentIds = new ArrayList<>();

    // Transcript tab components
    private JTextField txtTranscriptSearch;
    private JComboBox<String> cmbTranscriptStudent;
    private JEditorPane txtTranscriptPreview;

    // Admin Panel components
    private DefaultTableModel adminTableModel;
    private JTable adminTable;
    private JComboBox<String> cmbAdminFilter;
    private JLabel lblAdminHonors;
    private JLabel lblAdminProbation;
    private JLabel lblAdminArchived;

    // Backing lists for searchable dropdowns
    private final List<String> allStudentLabels = new ArrayList<>();
    private final List<String> allCourseLabels = new ArrayList<>();

    public MainFrame(StudentRecordService service, DatabaseManager dbManager) {
        this.service = service;
        this.dbManager = dbManager;
        setTitle("Student Record System — Academic Portal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 750);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        setIconImage(createAppIcon());

        initUI(CARD_STUDENTS);
        refreshAllData();
    }

    private void initUI(String initialCard) {
        navButtons.clear();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);

        // Apple-style floating canvas with subtle gradient backdrop
        JPanel root = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(
                        0, 0, Theme.pageBg(),
                        getWidth(), getHeight(), Theme.pageBgAccent());
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Left Apple-style Floating Rounded Sidebar
        JPanel sidebar = createSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // Right Main Area (Floating Rounded Header + Cards)
        JPanel mainArea = new JPanel(new BorderLayout(0, 14));
        mainArea.setOpaque(false);

        JPanel topBar = Theme.createCard();
        topBar.setLayout(new BorderLayout());
        topBar.setBorder(new EmptyBorder(14, 22, 14, 22));
        lblPageTitle = new JLabel("Student Directory");
        lblPageTitle.setFont(Theme.FONT_TITLE);
        lblPageTitle.setForeground(Theme.textPrimary());

        lblPageSubtitle = new JLabel("Register, search, and manage undergraduate and graduate students.");
        lblPageSubtitle.setFont(Theme.FONT_SUBTITLE);
        lblPageSubtitle.setForeground(Theme.textMuted());

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(lblPageTitle);
        titleBox.add(lblPageSubtitle);
        topBar.add(titleBox, BorderLayout.WEST);

        // SaaS Top-Right Term Pill (Rounded Apple-style badge)
        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        topActions.setOpaque(false);
        JLabel termBadge = new JLabel("AY 2026-2027") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.isDarkMode() ? new Color(30, 58, 138, 140) : new Color(219, 234, 254));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        termBadge.setOpaque(false);
        termBadge.setFont(Theme.FONT_SEMIBOLD);
        termBadge.setForeground(Theme.isDarkMode() ? new Color(191, 219, 254) : new Color(30, 58, 138));
        termBadge.setBorder(new EmptyBorder(6, 14, 6, 14));
        topActions.add(termBadge);
        topBar.add(topActions, BorderLayout.EAST);

        contentCards.setBorder(new EmptyBorder(0, 0, 0, 0));
        contentCards.add(createStudentsPanel(), CARD_STUDENTS);
        contentCards.add(createCoursesPanel(), CARD_COURSES);
        contentCards.add(createEnrollmentPanel(), CARD_ENROLLMENTS);
        contentCards.add(createTranscriptPanel(), CARD_TRANSCRIPT);
        contentCards.add(createAdminPanel(), CARD_ADMIN);
        contentCards.add(createSettingsPanel(), CARD_SETTINGS);

        mainArea.add(topBar, BorderLayout.NORTH);
        mainArea.add(contentCards, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);

        setContentPane(root);
        if (CARD_SETTINGS.equals(initialCard)) {
            switchSection(CARD_SETTINGS, "Settings & Backup",
                    "Customize appearance (Light/Dark mode) and create contingency database backups.");
        } else {
            switchSection(CARD_STUDENTS, "Student Directory",
                    "Register, search, and manage undergraduate and graduate students.");
        }
        revalidate();
        repaint();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Color top = Theme.isDarkMode() ? new Color(17, 24, 39, 242) : new Color(255, 255, 255, 238);
                Color bot = Theme.isDarkMode() ? new Color(15, 23, 42, 245) : new Color(248, 250, 252, 230);
                g2.setPaint(new GradientPaint(0, 0, top, 0, h, bot));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 24, 24);
                g2.setColor(Theme.borderColor());
                g2.drawRoundRect(0, 0, w - 1, h - 1, 24, 24);
                g2.dispose();
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(246, 0));
        sidebar.setBorder(new EmptyBorder(20, 14, 18, 14));

        // Modern Apple-style Brand Header
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(2, 6, 22, 6));

        JLabel badge = new JLabel(new ImageIcon(createAppIcon().getScaledInstance(40, 40, Image.SCALE_SMOOTH)));
        String titleColor = Theme.isDarkMode() ? "#F8FAFC" : "#0F172A";
        String subColor = Theme.isDarkMode() ? "#93C5FD" : "#2563EB";
        JLabel appName = new JLabel("<html><b style='color:" + titleColor + ";font-size:13px;'>Student Record</b><br><span style='color:" + subColor + ";font-size:10px;'>Academic Portal</span></html>");
        appName.setFont(Theme.FONT_SEMIBOLD);
        brand.add(badge, BorderLayout.WEST);
        brand.add(appName, BorderLayout.CENTER);
        sidebar.add(brand, BorderLayout.NORTH);

        // Nav Menu with Apple-style taller rounded icon-box tabs
        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));

        addNavItem(menu, "Students", Icons.Type.USERS, new Color(37, 99, 235), CARD_STUDENTS, "Student Directory",
                "Register, search, and manage undergraduate and graduate students.");
        menu.add(Box.createVerticalStrut(10));
        addNavItem(menu, "Courses", Icons.Type.BOOK, new Color(5, 150, 105), CARD_COURSES, "Course Catalog",
                "Add and manage academic subjects and credit units.");
        menu.add(Box.createVerticalStrut(10));
        addNavItem(menu, "Enrollments & Grades", Icons.Type.CLIPBOARD, new Color(124, 58, 237), CARD_ENROLLMENTS, "Enrollments & Grading",
                "Enroll students per term and encode 0-100 grades or INC/DRP.");
        menu.add(Box.createVerticalStrut(10));
        addNavItem(menu, "Transcript & GWA", Icons.Type.FILE_TEXT, new Color(217, 119, 6), CARD_TRANSCRIPT, "Official Transcript & GWA",
                "Preview academic standing and export official transcripts to PDF.");
        menu.add(Box.createVerticalStrut(10));
        addNavItem(menu, "Admin Panel", Icons.Type.SHIELD, new Color(225, 29, 72), CARD_ADMIN, "Registrar Admin Panel",
                "View Honor Roll (Dean's List), Probation watchlist, and academic standing analytics.");

        sidebar.add(menu, BorderLayout.CENTER);

        // Bottom Settings Navigation (taller rounded box with colored icon badge)
        JPanel bottomMenu = new JPanel();
        bottomMenu.setOpaque(false);
        bottomMenu.setLayout(new BoxLayout(bottomMenu, BoxLayout.Y_AXIS));
        bottomMenu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.borderColor()),
                new EmptyBorder(14, 0, 4, 0)
        ));
        addNavItem(bottomMenu, "Settings", Icons.Type.SETTINGS, new Color(14, 165, 233), CARD_SETTINGS, "Settings & Backup",
                "Customize appearance (Light/Dark mode) and create contingency database backups.");
        sidebar.add(bottomMenu, BorderLayout.SOUTH);
        return sidebar;
    }

    private void addNavItem(JPanel menu, String label, Icons.Type iconType, Color iconColor,
                            String cardKey, String title, String subtitle) {
        NavButton btn = new NavButton(label, iconType, iconColor, cardKey);
        btn.addActionListener(e -> switchSection(cardKey, title, subtitle));
        navButtons.add(btn);
        menu.add(btn);
    }

    private void switchSection(String cardKey, String title, String subtitle) {
        cardLayout.show(contentCards, cardKey);
        lblPageTitle.setText(title);
        lblPageSubtitle.setText(subtitle);
        for (NavButton btn : navButtons) {
            btn.setSelectedCard(cardKey);
        }
    }

    private JPanel createStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);

        // Top Stack: Student Form at top + Instant Search Bar
        JPanel topStack = new JPanel(new BorderLayout(0, 10));
        topStack.setOpaque(false);

        // Form Card (Moved to Top)
        JPanel formCard = Theme.createCard();
        formCard.setLayout(new BorderLayout(0, 10));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtStudentId = Theme.createTextField(14);
        txtStudentName = Theme.createTextField(18);
        txtStudentEmail = Theme.createTextField(18);
        cmbStudentProgram = new JComboBox<>(new String[]{
                "BS Information Technology",
                "BS Computer Science",
                "BS Information Systems",
                "BS Computer Engineering",
                "BS Accountancy",
                "BS Business Administration",
                "BS Civil Engineering",
                "BS Nursing",
                "BS Psychology",
                "BS Education",
                "MS Computer Science",
                "MS Information Technology",
                "Master in Business Administration"
        });
        cmbStudentProgram.setEditable(true);
        Theme.styleComboBox(cmbStudentProgram);

        cmbYearLevel = new JComboBox<>(new String[]{
                "1st Year", "2nd Year", "3rd Year", "4th Year", "5th Year"
        });
        Theme.styleComboBox(cmbYearLevel);

        cmbStudentType = new JComboBox<>(new String[]{UndergraduateStudent.TYPE, GraduateStudent.TYPE});
        Theme.styleComboBox(cmbStudentType);

        addFormRow(form, gbc, 0, "Student ID:", txtStudentId, "Full Name:", txtStudentName);
        addFormRow(form, gbc, 1, "Email:", txtStudentEmail, "Program:", cmbStudentProgram);
        addFormRow(form, gbc, 2, "Year Level:", cmbYearLevel, "Student Level:", cmbStudentType);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setOpaque(false);
        JButton btnAdd = Theme.createButton("Add Student", Icons.of(Icons.Type.PLUS, 14, Color.WHITE),
                Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        JButton btnUpdate = Theme.createButton("Update Selected", Icons.of(Icons.Type.EDIT, 14, Color.WHITE),
                Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        JButton btnArchive = Theme.createButton("Archive / Restore", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        JButton btnDelete = Theme.createButton("Delete Selected", Icons.of(Icons.Type.TRASH, 14, Color.WHITE),
                Theme.DANGER_BTN, Theme.DANGER_HOVER);
        JButton btnClear = Theme.createButton("Clear Form", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);

        btnAdd.addActionListener(e -> handleAddStudent());
        btnUpdate.addActionListener(e -> handleUpdateStudent());
        btnArchive.addActionListener(e -> handleToggleArchiveStudent());
        btnDelete.addActionListener(e -> handleDeleteStudent());
        btnClear.addActionListener(e -> clearStudentForm());

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnArchive);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(btnPanel, BorderLayout.SOUTH);
        topStack.add(formCard, BorderLayout.NORTH);

        // Search Card (Auto-filtering YouTube-style fuzzy search)
        JPanel searchCard = Theme.createCard();
        searchCard.setLayout(new GridBagLayout());
        GridBagConstraints sgbc = new GridBagConstraints();
        sgbc.insets = new Insets(0, 6, 0, 6);
        sgbc.fill = GridBagConstraints.HORIZONTAL;
        txtStudentSearch = Theme.createTextField(28);
        txtStudentSearch.setToolTipText("Instant search: type any letters from ID, name, or program");
        attachLiveFilter(txtStudentSearch, () -> refreshStudentTable(txtStudentSearch.getText()));
        sgbc.gridx = 0; sgbc.weightx = 0; searchCard.add(new JLabel(Icons.of(Icons.Type.SEARCH, 16, Theme.textMuted())), sgbc);
        sgbc.gridx = 1; sgbc.weightx = 0; searchCard.add(Theme.createFieldLabel("Instant Search:"), sgbc);
        sgbc.gridx = 2; sgbc.weightx = 1.0; searchCard.add(txtStudentSearch, sgbc);
        topStack.add(searchCard, BorderLayout.SOUTH);
        panel.add(topStack, BorderLayout.NORTH);

        // Table Card (Center)
        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout());
        studentTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Email", "Program", "Year", "Level", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = Theme.createTable(studentTableModel);
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() >= 0) {
                populateStudentFormFromSelection();
            }
        });
        JScrollPane tableScroll = new JScrollPane(studentTable);
        tableScroll.setBorder(new LineBorder(Theme.borderColor(), 1));
        tableCard.add(tableScroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        // Bottom SaaS KPI Strip (Moved to Bottom)
        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        lblKpiStudents = new JLabel("0");
        lblKpiCourses = new JLabel("0");
        lblKpiEnrollments = new JLabel("0");
        kpiRow.add(createKpiCard("Total Students", "Registered profiles", lblKpiStudents, Icons.Type.USERS, new Color(37, 99, 235)));
        kpiRow.add(createKpiCard("Active Courses", "Subject catalog", lblKpiCourses, Icons.Type.BOOK, new Color(5, 150, 105)));
        kpiRow.add(createKpiCard("Total Enrollments", "Term class records", lblKpiEnrollments, Icons.Type.CLIPBOARD, new Color(124, 58, 237)));
        panel.add(kpiRow, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel searchCard = Theme.createCard();
        searchCard.setLayout(new GridBagLayout());
        GridBagConstraints cgbc = new GridBagConstraints();
        cgbc.insets = new Insets(0, 6, 0, 6);
        cgbc.fill = GridBagConstraints.HORIZONTAL;
        txtCourseSearch = Theme.createTextField(28);
        txtCourseSearch.setToolTipText("Instant search: type any letters from course code or title");
        attachLiveFilter(txtCourseSearch, () -> refreshCourseTable(txtCourseSearch.getText()));
        cgbc.gridx = 0; cgbc.weightx = 0; searchCard.add(new JLabel(Icons.of(Icons.Type.SEARCH, 16, Theme.textMuted())), cgbc);
        cgbc.gridx = 1; cgbc.weightx = 0; searchCard.add(Theme.createFieldLabel("Instant Course Search:"), cgbc);
        cgbc.gridx = 2; cgbc.weightx = 1.0; searchCard.add(txtCourseSearch, cgbc);
        panel.add(searchCard, BorderLayout.NORTH);

        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout());
        courseTableModel = new DefaultTableModel(new String[]{"Course Code", "Course Title", "Credits"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        courseTable = Theme.createTable(courseTableModel);
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && courseTable.getSelectedRow() >= 0) {
                populateCourseFormFromSelection();
            }
        });
        JScrollPane scroll = new JScrollPane(courseTable);
        scroll.setBorder(new LineBorder(Theme.borderColor(), 1));
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        JPanel formCard = Theme.createCard();
        formCard.setLayout(new BorderLayout(0, 12));

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCourseCode = Theme.createTextField(12);
        txtCourseTitle = Theme.createTextField(24);
        JPanel creditsStepper = createCreditsStepper();

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; form.add(Theme.createFieldLabel("Course Code:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.25; form.add(txtCourseCode, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(Theme.createFieldLabel("Course Title:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.55; form.add(txtCourseTitle, gbc);
        gbc.gridx = 4; gbc.weightx = 0; form.add(Theme.createFieldLabel("Credits:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.20; form.add(creditsStepper, gbc);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btns.setOpaque(false);
        JButton btnAddCourse = Theme.createButton("Add Course", Icons.of(Icons.Type.PLUS, 14, Color.WHITE),
                Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        JButton btnUpdateCourse = Theme.createButton("Update Selected", Icons.of(Icons.Type.EDIT, 14, Color.WHITE),
                Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        JButton btnDeleteCourse = Theme.createButton("Delete Selected", Icons.of(Icons.Type.TRASH, 14, Color.WHITE),
                Theme.DANGER_BTN, Theme.DANGER_HOVER);
        JButton btnClearCourse = Theme.createButton("Clear", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        btnAddCourse.addActionListener(e -> handleAddCourse());
        btnUpdateCourse.addActionListener(e -> handleUpdateCourse());
        btnDeleteCourse.addActionListener(e -> handleDeleteCourse());
        btnClearCourse.addActionListener(e -> clearCourseForm());
        btns.add(btnAddCourse);
        btns.add(btnUpdateCourse);
        btns.add(btnDeleteCourse);
        btns.add(btnClearCourse);

        formCard.add(form, BorderLayout.CENTER);
        formCard.add(btns, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Horizontal sideways stepper [-  3  +] for course credit units (1-12).
     */
    private JPanel createCreditsStepper() {
        JPanel stepper = new JPanel(new BorderLayout(6, 0));
        stepper.setOpaque(false);

        JButton btnMinus = Theme.createButton("-", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        btnMinus.setBorder(new EmptyBorder(6, 12, 6, 12));

        lblCourseCredits = new JLabel(String.valueOf(courseCreditsValue), SwingConstants.CENTER);
        lblCourseCredits.setFont(Theme.FONT_SEMIBOLD);
        lblCourseCredits.setForeground(Theme.textPrimary());
        lblCourseCredits.setOpaque(true);
        lblCourseCredits.setBackground(Theme.inputBg());
        lblCourseCredits.setBorder(new LineBorder(Theme.inputBorder(), 1, true));
        lblCourseCredits.setPreferredSize(new Dimension(44, 34));

        JButton btnPlus = Theme.createButton("+", Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        btnPlus.setBorder(new EmptyBorder(6, 12, 6, 12));

        btnMinus.addActionListener(e -> {
            if (courseCreditsValue > 1) {
                courseCreditsValue--;
                lblCourseCredits.setText(String.valueOf(courseCreditsValue));
            }
        });
        btnPlus.addActionListener(e -> {
            if (courseCreditsValue < 12) {
                courseCreditsValue++;
                lblCourseCredits.setText(String.valueOf(courseCreditsValue));
            }
        });

        stepper.add(btnMinus, BorderLayout.WEST);
        stepper.add(lblCourseCredits, BorderLayout.CENTER);
        stepper.add(btnPlus, BorderLayout.EAST);
        return stepper;
    }

    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        // Top Enrollment Card
        JPanel enrollCard = Theme.createCard();
        enrollCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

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
        Theme.styleComboBox(cmbSemester);
        JButton btnEnroll = Theme.createButton("Enroll Student", Icons.of(Icons.Type.PLUS, 14, Color.WHITE),
                Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        btnEnroll.addActionListener(e -> handleEnroll());

        gbc.gridy = 0;
        gbc.gridx = 0; gbc.weightx = 0; enrollCard.add(Theme.createFieldLabel("Student:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.35; enrollCard.add(cmbEnrollStudent, gbc);
        gbc.gridx = 2; gbc.weightx = 0; enrollCard.add(Theme.createFieldLabel("Course:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.35; enrollCard.add(cmbEnrollCourse, gbc);
        gbc.gridx = 4; gbc.weightx = 0; enrollCard.add(Theme.createFieldLabel("Semester:"), gbc);
        gbc.gridx = 5; gbc.weightx = 0.25; enrollCard.add(cmbSemester, gbc);
        gbc.gridx = 6; gbc.weightx = 0; enrollCard.add(btnEnroll, gbc);
        panel.add(enrollCard, BorderLayout.NORTH);

        // Center Table Card (with instant fuzzy filter bar — no button needed)
        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout(0, 10));

        JPanel filterBar = new JPanel(new GridBagLayout());
        filterBar.setOpaque(false);
        GridBagConstraints egbc = new GridBagConstraints();
        egbc.insets = new Insets(0, 6, 0, 6);
        egbc.fill = GridBagConstraints.HORIZONTAL;
        txtEnrollmentSearch = Theme.createTextField(24);
        txtEnrollmentSearch.setToolTipText("Instant search: type any letters from student, course, or semester");
        attachLiveFilter(txtEnrollmentSearch, () -> refreshEnrollmentTable(txtEnrollmentSearch.getText()));
        egbc.gridx = 0; egbc.weightx = 0; filterBar.add(new JLabel(Icons.of(Icons.Type.SEARCH, 16, Theme.textMuted())), egbc);
        egbc.gridx = 1; egbc.weightx = 0; filterBar.add(Theme.createFieldLabel("Instant Filter (Student / Course / Semester):"), egbc);
        egbc.gridx = 2; egbc.weightx = 1.0; filterBar.add(txtEnrollmentSearch, egbc);
        tableCard.add(filterBar, BorderLayout.NORTH);

        enrollmentTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Course", "Title", "Credits", "Semester", "Numeric", "Remark", "CHED (1.0-5.0)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        enrollmentTable = Theme.createTable(enrollmentTableModel);
        JScrollPane scroll = new JScrollPane(enrollmentTable);
        scroll.setBorder(new LineBorder(Theme.borderColor(), 1));
        tableCard.add(scroll, BorderLayout.CENTER);
        panel.add(tableCard, BorderLayout.CENTER);

        // Bottom Grade Entry Card
        JPanel gradeCard = Theme.createCard();
        gradeCard.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        txtNumericGrade = Theme.createTextField(8);
        txtNumericGrade.setToolTipText("Enter 0 to 100; automatically converts to 1.00-5.00 scale");
        JButton btnRecordGrade = Theme.createButton("Save Grade (0-100)", Icons.of(Icons.Type.EDIT, 14, Color.WHITE),
                Theme.SUCCESS_BTN, Theme.SUCCESS_HOVER);
        JButton btnMarkInc = Theme.createButton("Mark INC", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        JButton btnMarkDrp = Theme.createButton("Mark DRP", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        JButton btnDropEnrollment = Theme.createButton("Drop Selected", Icons.of(Icons.Type.TRASH, 14, Color.WHITE),
                Theme.DANGER_BTN, Theme.DANGER_HOVER);
        btnRecordGrade.addActionListener(e -> handleRecordGrade());
        btnMarkInc.addActionListener(e -> handleMarkStatus(Enrollment.STATUS_INC));
        btnMarkDrp.addActionListener(e -> handleMarkStatus(Enrollment.STATUS_DRP));
        btnDropEnrollment.addActionListener(e -> handleDropEnrollment());

        gradeCard.add(Theme.createFieldLabel("Grade (0-100):"));
        gradeCard.add(txtNumericGrade);
        gradeCard.add(btnRecordGrade);
        gradeCard.add(btnMarkInc);
        gradeCard.add(btnMarkDrp);
        gradeCard.add(btnDropEnrollment);
        panel.add(gradeCard, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createKpiCard(String title, String subtitle, JLabel valueLabel, Icons.Type iconType, Color accent) {
        JPanel card = Theme.createCard();
        card.setLayout(new BorderLayout(14, 0));

        // Modern soft-tinted rounded squircle icon badge
        JPanel iconBadge = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), Theme.isDarkMode() ? 45 : 26));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        iconBadge.setOpaque(false);
        iconBadge.setPreferredSize(new Dimension(48, 48));
        iconBadge.add(new JLabel(Icons.of(iconType, 22, Theme.isDarkMode() ? accent.brighter() : accent)));

        JPanel text = new JPanel(new GridLayout(3, 1, 0, 1));
        text.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.FONT_SEMIBOLD);
        lblTitle.setForeground(Theme.textMuted());

        valueLabel.setFont(Theme.FONT_TITLE);
        valueLabel.setForeground(Theme.textPrimary());

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font(Theme.FONT_REGULAR.getName(), Font.PLAIN, 11));
        lblSub.setForeground(Theme.textMuted());

        text.add(lblTitle);
        text.add(valueLabel);
        text.add(lblSub);

        card.add(iconBadge, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createTranscriptPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel topCard = Theme.createCard();
        topCard.setLayout(new GridBagLayout());
        GridBagConstraints tgbc = new GridBagConstraints();
        tgbc.insets = new Insets(2, 6, 2, 6);
        tgbc.fill = GridBagConstraints.HORIZONTAL;

        txtTranscriptSearch = Theme.createTextField(14);
        txtTranscriptSearch.setToolTipText("Type a student name or ID to filter the dropdown");
        txtTranscriptSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { filterTranscriptStudents(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { filterTranscriptStudents(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { filterTranscriptStudents(); }
        });

        cmbTranscriptStudent = new JComboBox<>();
        cmbTranscriptStudent.setPreferredSize(new Dimension(340, 34));
        Theme.styleComboBox(cmbTranscriptStudent);

        JButton btnGenerate = Theme.createButton("Generate Transcript", Icons.of(Icons.Type.FILE_TEXT, 14, Color.WHITE),
                Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        JButton btnExportPdf = Theme.createButton("Export to PDF", Icons.of(Icons.Type.PDF, 14, Color.WHITE),
                Theme.SUCCESS_BTN, Theme.SUCCESS_HOVER);
        btnGenerate.addActionListener(e -> handleGenerateTranscript());
        btnExportPdf.addActionListener(e -> handleExportTranscriptPdf());

        tgbc.gridx = 0; tgbc.weightx = 0; topCard.add(Theme.createFieldLabel("Search:"), tgbc);
        tgbc.gridx = 1; tgbc.weightx = 0.28; topCard.add(txtTranscriptSearch, tgbc);
        tgbc.gridx = 2; tgbc.weightx = 0; topCard.add(Theme.createFieldLabel("Student:"), tgbc);
        tgbc.gridx = 3; tgbc.weightx = 0.72; topCard.add(cmbTranscriptStudent, tgbc);
        tgbc.gridx = 4; tgbc.weightx = 0; topCard.add(btnGenerate, tgbc);
        tgbc.gridx = 5; tgbc.weightx = 0; topCard.add(btnExportPdf, tgbc);
        panel.add(topCard, BorderLayout.NORTH);

        JPanel previewCard = Theme.createCard();
        previewCard.setLayout(new BorderLayout());
        txtTranscriptPreview = new JEditorPane("text/html", "");
        txtTranscriptPreview.setEditable(false);
        txtTranscriptPreview.putClientProperty(JEditorPane.HONOR_DISPLAY_PROPERTIES, Boolean.TRUE);
        txtTranscriptPreview.setFont(Theme.FONT_REGULAR);
        txtTranscriptPreview.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(txtTranscriptPreview);
        scroll.setBorder(new LineBorder(Theme.borderColor(), 1));
        previewCard.add(scroll, BorderLayout.CENTER);
        panel.add(previewCard, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 3, 14, 0));
        kpiRow.setOpaque(false);
        lblAdminHonors = new JLabel("0");
        lblAdminProbation = new JLabel("0");
        lblAdminArchived = new JLabel("0");
        kpiRow.add(createKpiCard("Dean's List / Distinction", "Top academic performers", lblAdminHonors, Icons.Type.SHIELD, new Color(5, 150, 105)));
        kpiRow.add(createKpiCard("Academic Probation", "Needs academic advising", lblAdminProbation, Icons.Type.CLIPBOARD, new Color(220, 38, 38)));
        kpiRow.add(createKpiCard("Archived Records", "Soft-deleted profiles", lblAdminArchived, Icons.Type.DATABASE, new Color(100, 116, 139)));
        panel.add(kpiRow, BorderLayout.NORTH);

        JPanel tableCard = Theme.createCard();
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterBar.setOpaque(false);
        cmbAdminFilter = new JComboBox<>(new String[]{
                "All Students",
                "Dean's List / Distinction",
                "Good Standing",
                "Academic Probation",
                "Archived Only"
        });
        cmbAdminFilter.setPreferredSize(new Dimension(240, 34));
        Theme.styleComboBox(cmbAdminFilter);
        cmbAdminFilter.addActionListener(e -> refreshAdminTable());

        JButton btnRefreshAdmin = Theme.createButton("Refresh Analytics", Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        btnRefreshAdmin.addActionListener(e -> refreshAdminTable());

        JButton btnBatchPromote = Theme.createButton("Batch Promote Year Level", Icons.of(Icons.Type.USERS, 14, Color.WHITE),
                Theme.SUCCESS_BTN, Theme.SUCCESS_HOVER);
        btnBatchPromote.setToolTipText("Promote all eligible active students (excluding Probation & Archived) to next year");
        btnBatchPromote.addActionListener(e -> handleBatchPromote());

        filterBar.add(Theme.createFieldLabel("Filter by Academic Standing:"));
        filterBar.add(cmbAdminFilter);
        filterBar.add(btnRefreshAdmin);
        filterBar.add(btnBatchPromote);
        tableCard.add(filterBar, BorderLayout.NORTH);

        adminTableModel = new DefaultTableModel(
                new String[]{"Student ID", "Full Name", "Program", "Level", "Status", "Cumulative GWA", "Academic Standing"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        adminTable = Theme.createTable(adminTableModel);
        JScrollPane scroll = new JScrollPane(adminTable);
        scroll.setBorder(new LineBorder(Theme.borderColor(), 1));
        tableCard.add(scroll, BorderLayout.CENTER);

        panel.add(tableCard, BorderLayout.CENTER);
        return panel;
    }

    private void handleBatchPromote() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Promote all eligible active students (excluding Academic Probation & Archived) to the next year level?",
                "Confirm Batch Promotion", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int count = service.promoteEligibleStudents();
                refreshAllData();
                showInfo("Promoted " + count + " eligible student(s) to the next year level.");
            } catch (StudentRecordException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setOpaque(false);

        JPanel stack = new JPanel();
        stack.setOpaque(false);
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));

        // Appearance / Dark Mode Card
        JPanel appearanceCard = Theme.createCard();
        appearanceCard.setLayout(new BorderLayout(16, 8));
        appearanceCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel appText = new JPanel(new GridLayout(2, 1, 0, 4));
        appText.setOpaque(false);
        JLabel lblAppTitle = new JLabel("Appearance & Theme");
        lblAppTitle.setFont(Theme.FONT_BOLD);
        lblAppTitle.setForeground(Theme.textPrimary());
        JLabel lblAppDesc = new JLabel("Switch between clean Light Mode and eye-friendly Dark Mode.");
        lblAppDesc.setFont(Theme.FONT_SUBTITLE);
        lblAppDesc.setForeground(Theme.textMuted());
        appText.add(lblAppTitle);
        appText.add(lblAppDesc);

        Icons.Type modeIcon = Theme.isDarkMode() ? Icons.Type.SUN : Icons.Type.MOON;
        JButton btnToggleDark = Theme.createButton(
                Theme.isDarkMode() ? "Switch to Light Mode" : "Switch to Dark Mode",
                Icons.of(modeIcon, 15, Color.WHITE),
                Theme.PRIMARY_BTN, Theme.PRIMARY_HOVER);
        btnToggleDark.addActionListener(e -> {
            Theme.setDarkMode(!Theme.isDarkMode());
            Theme.init();
            initUI(CARD_SETTINGS);
            refreshAllData();
            showInfo(Theme.isDarkMode() ? "Dark Mode enabled." : "Light Mode enabled.");
        });
        JPanel appBtnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        appBtnWrap.setOpaque(false);
        appBtnWrap.add(btnToggleDark);

        appearanceCard.add(appText, BorderLayout.CENTER);
        appearanceCard.add(appBtnWrap, BorderLayout.EAST);

        // Database Contingency Backup Card
        JPanel backupCard = Theme.createCard();
        backupCard.setLayout(new BorderLayout(16, 8));
        backupCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel bakText = new JPanel(new GridLayout(2, 1, 0, 4));
        bakText.setOpaque(false);
        JLabel lblBakTitle = new JLabel("Database Contingency Backup");
        lblBakTitle.setFont(Theme.FONT_BOLD);
        lblBakTitle.setForeground(Theme.textPrimary());
        JLabel lblBakDesc = new JLabel("Create a full backup copy of student_records.db in backups/ or choose a custom location.");
        lblBakDesc.setFont(Theme.FONT_SUBTITLE);
        lblBakDesc.setForeground(Theme.textMuted());
        bakText.add(lblBakTitle);
        bakText.add(lblBakDesc);

        JPanel bakBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bakBtns.setOpaque(false);
        JButton btnQuickBackup = Theme.createButton("Backup Full Database",
                Icons.of(Icons.Type.DATABASE, 15, Color.WHITE),
                Theme.SUCCESS_BTN, Theme.SUCCESS_HOVER);
        JButton btnSaveAsBackup = Theme.createButton("Save Backup As...", Theme.SECONDARY_BTN, Theme.SECONDARY_HOVER);
        btnQuickBackup.addActionListener(e -> handleQuickBackup());
        btnSaveAsBackup.addActionListener(e -> handleSaveAsBackup());
        bakBtns.add(btnQuickBackup);
        bakBtns.add(btnSaveAsBackup);

        backupCard.add(bakText, BorderLayout.CENTER);
        backupCard.add(bakBtns, BorderLayout.EAST);

        stack.add(appearanceCard);
        stack.add(Box.createVerticalStrut(14));
        stack.add(backupCard);
        panel.add(stack, BorderLayout.NORTH);
        return panel;
    }

    private void handleQuickBackup() {
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        Path target = Path.of("backups", "student_records_backup_" + stamp + ".db");
        try {
            Path saved = dbManager.backupDatabase(target);
            showInfo("Database backup saved: " + saved.getFileName());
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleSaveAsBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Database Backup");
        String stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        chooser.setSelectedFile(new java.io.File("student_records_backup_" + stamp + ".db"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                Path saved = dbManager.backupDatabase(chooser.getSelectedFile().toPath());
                showInfo("Database backup saved: " + saved.getFileName());
            } catch (StudentRecordException ex) {
                showError(ex.getMessage());
            }
        }
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row,
                            String label1, Component field1, String label2, Component field2) {
        gbc.gridy = row;
        gbc.gridx = 0; gbc.weightx = 0; form.add(Theme.createFieldLabel(label1), gbc);
        gbc.gridx = 1; gbc.weightx = 0.5; form.add(field1, gbc);
        gbc.gridx = 2; gbc.weightx = 0; form.add(Theme.createFieldLabel(label2), gbc);
        gbc.gridx = 3; gbc.weightx = 0.5; form.add(field2, gbc);
    }

    private Image createAppIcon() {
        BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        GradientPaint gp = new GradientPaint(0, 0, new Color(37, 99, 235), 64, 64, new Color(30, 58, 138));
        g.setPaint(gp);
        g.fillRoundRect(2, 2, 60, 60, 16, 16);
        Icons.of(Icons.Type.LOGO, 40, Color.WHITE).paintIcon(null, g, 12, 12);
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

    private void handleToggleArchiveStudent() {
        int row = studentTable.getSelectedRow();
        if (row < 0) {
            showError("Please select a student row to archive or restore.");
            return;
        }
        String studentId = (String) studentTableModel.getValueAt(row, 0);
        try {
            String nextStatus = service.toggleStudentArchive(studentId);
            refreshAllData();
            showInfo("Student " + studentId + " is now " + nextStatus + ".");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleAddCourse() {
        try {
            String code = txtCourseCode.getText().trim().toUpperCase();
            String title = txtCourseTitle.getText().trim();
            service.addCourse(new Course(code, title, courseCreditsValue));
            clearCourseForm();
            refreshAllData();
            showInfo("Course added successfully.");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdateCourse() {
        try {
            String code = txtCourseCode.getText().trim().toUpperCase();
            String title = txtCourseTitle.getText().trim();
            service.updateCourse(new Course(code, title, courseCreditsValue));
            refreshAllData();
            showInfo("Course updated successfully.");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void populateCourseFormFromSelection() {
        int row = courseTable.getSelectedRow();
        if (row < 0) return;
        txtCourseCode.setText((String) courseTableModel.getValueAt(row, 0));
        txtCourseTitle.setText((String) courseTableModel.getValueAt(row, 1));
        courseCreditsValue = (Integer) courseTableModel.getValueAt(row, 2);
        lblCourseCredits.setText(String.valueOf(courseCreditsValue));
    }

    private void clearCourseForm() {
        txtCourseCode.setText("");
        txtCourseTitle.setText("");
        courseCreditsValue = 3;
        lblCourseCredits.setText("3");
        courseTable.clearSelection();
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
                clearCourseForm();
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
        if (row < 0 || row >= displayedEnrollmentIds.size()) {
            showError("Please select an enrollment row first.");
            return;
        }
        int enrollmentId = displayedEnrollmentIds.get(row);
        try {
            double grade = Double.parseDouble(txtNumericGrade.getText().trim());
            service.recordGrade(enrollmentId, grade);
            txtNumericGrade.setText("");
            refreshAllData();
            showInfo("Grade saved and GWA updated.");
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric grade (0 to 100).");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleMarkStatus(String status) {
        int row = enrollmentTable.getSelectedRow();
        if (row < 0 || row >= displayedEnrollmentIds.size()) {
            showError("Please select an enrollment row first.");
            return;
        }
        int enrollmentId = displayedEnrollmentIds.get(row);
        try {
            service.markGradeStatus(enrollmentId, status);
            refreshAllData();
            showInfo("Enrollment marked as " + status + " (excluded from GWA).");
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleDropEnrollment() {
        int row = enrollmentTable.getSelectedRow();
        if (row < 0 || row >= displayedEnrollmentIds.size()) {
            showError("Please select an enrollment row to drop.");
            return;
        }
        int enrollmentId = displayedEnrollmentIds.get(row);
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
        if (studentVal.isEmpty() || "(No matching student)".equals(studentVal)) {
            showError("No matching student selected.");
            return;
        }
        String studentId = extractCode(studentVal);
        try {
            String html = service.generateTranscriptHtml(studentId);
            txtTranscriptPreview.setText(html);
            txtTranscriptPreview.setCaretPosition(0);
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleExportTranscriptPdf() {
        String studentVal = getComboText(cmbTranscriptStudent);
        if (studentVal.isEmpty() || "(No matching student)".equals(studentVal)) {
            showError("No matching student selected.");
            return;
        }
        String studentId = extractCode(studentVal);
        Path target = Path.of("exports", "transcript_" + studentId + ".pdf");
        try {
            Path saved = service.exportTranscriptToPdf(studentId, target);
            handleGenerateTranscript();
            showInfo("PDF exported: " + saved.getFileName());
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
        String program = getComboText(cmbStudentProgram);
        int year = cmbYearLevel.getSelectedIndex() + 1;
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
        cmbStudentProgram.setSelectedItem(studentTableModel.getValueAt(row, 3));
        int year = (Integer) studentTableModel.getValueAt(row, 4);
        if (year >= 1 && year <= cmbYearLevel.getItemCount()) {
            cmbYearLevel.setSelectedIndex(year - 1);
        }
        cmbStudentType.setSelectedItem(studentTableModel.getValueAt(row, 5));
    }

    private void clearStudentForm() {
        txtStudentId.setText("");
        txtStudentName.setText("");
        txtStudentEmail.setText("");
        if (cmbStudentProgram.getItemCount() > 0) {
            cmbStudentProgram.setSelectedIndex(0);
        }
        cmbYearLevel.setSelectedIndex(0);
        cmbStudentType.setSelectedIndex(0);
        studentTable.clearSelection();
    }

    private void refreshAllData() {
        refreshStudentTable(txtStudentSearch != null ? txtStudentSearch.getText() : "");
        refreshCourseTable(txtCourseSearch != null ? txtCourseSearch.getText() : "");
        refreshEnrollmentTable(txtEnrollmentSearch != null ? txtEnrollmentSearch.getText() : "");
        refreshCombos();
        refreshKpis();
        refreshAdminTable();
    }

    private void refreshAdminTable() {
        if (adminTableModel == null) return;
        try {
            adminTableModel.setRowCount(0);
            int honors = 0;
            int probation = 0;
            int archived = 0;
            String filter = cmbAdminFilter != null ? (String) cmbAdminFilter.getSelectedItem() : "All Students";

            for (Student s : service.getAllStudents()) {
                double gwa = service.computeCumulativeGpa(s.getStudentId());
                String standing = s.computeAcademicStanding(gwa);
                if (!s.isActive()) archived++;
                if (s.isActive() && ("Dean's List".equals(standing) || "Graduate Distinction".equals(standing))) honors++;
                if (s.isActive() && "Academic Probation".equals(standing)) probation++;

                boolean show = switch (filter == null ? "All Students" : filter) {
                    case "Dean's List / Distinction" ->
                            s.isActive() && ("Dean's List".equals(standing) || "Graduate Distinction".equals(standing));
                    case "Good Standing" -> s.isActive() && "Good Standing".equals(standing);
                    case "Academic Probation" -> s.isActive() && "Academic Probation".equals(standing);
                    case "Archived Only" -> !s.isActive();
                    default -> true;
                };
                if (show) {
                    adminTableModel.addRow(new Object[]{
                            s.getStudentId(), s.getFullName(), s.getProgram(),
                            s.getStudentType(), s.getStatus(),
                            gwa > 0 ? String.format("%.2f", gwa) : "N/A",
                            standing
                    });
                }
            }
            if (lblAdminHonors != null) lblAdminHonors.setText(String.valueOf(honors));
            if (lblAdminProbation != null) lblAdminProbation.setText(String.valueOf(probation));
            if (lblAdminArchived != null) lblAdminArchived.setText(String.valueOf(archived));
        } catch (StudentRecordException ignored) {
        }
    }

    private void attachLiveFilter(JTextField field, Runnable onChange) {
        field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
            @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
            @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { onChange.run(); }
        });
    }

    private void refreshKpis() {
        try {
            if (lblKpiStudents != null) {
                lblKpiStudents.setText(String.valueOf(service.getAllStudents().size()));
                lblKpiCourses.setText(String.valueOf(service.getAllCourses().size()));
                lblKpiEnrollments.setText(String.valueOf(service.getAllEnrollments().size()));
            }
        } catch (StudentRecordException ignored) {
        }
    }

    private void refreshStudentTable(String filter) {
        try {
            studentTableModel.setRowCount(0);
            for (Student s : service.getAllStudents()) {
                if (SearchUtil.matchesFuzzy(filter, s.getStudentId(), s.getFullName(), s.getProgram(), s.getStatus())) {
                    studentTableModel.addRow(new Object[]{
                            s.getStudentId(), s.getFullName(), s.getEmail(),
                            s.getProgram(), s.getYearLevel(), s.getStudentType(), s.getStatus()
                    });
                }
            }
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshCourseTable(String filter) {
        try {
            courseTableModel.setRowCount(0);
            for (Course c : service.getAllCourses()) {
                if (SearchUtil.matchesFuzzy(filter, c.getCourseCode(), c.getTitle())) {
                    courseTableModel.addRow(new Object[]{c.getCourseCode(), c.getTitle(), c.getCredits()});
                }
            }
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshEnrollmentTable(String filter) {
        try {
            enrollmentTableModel.setRowCount(0);
            displayedEnrollmentIds.clear();

            java.util.Map<String, String> studentNames = new java.util.HashMap<>();
            for (Student s : service.getAllStudents()) {
                studentNames.put(s.getStudentId(), s.getFullName());
            }

            for (Enrollment e : service.getAllEnrollments()) {
                String fullName = studentNames.getOrDefault(e.getStudentId(), "");
                if (SearchUtil.matchesFuzzy(filter, e.getStudentId(), fullName,
                        e.getCourse().getCourseCode(), e.getCourse().getTitle(), e.getSemester(), e.getLetterGrade())) {
                    displayedEnrollmentIds.add(e.getEnrollmentId());
                    enrollmentTableModel.addRow(new Object[]{
                            e.getStudentId(),
                            fullName,
                            e.getCourse().getCourseCode(),
                            e.getCourse().getTitle(),
                            e.getCourse().getCredits(),
                            e.getSemester(),
                            e.hasGrade() ? String.format("%.2f", e.getNumericGrade()) : "N/A",
                            e.getLetterGrade(),
                            e.hasGrade() ? String.format("%.2f", e.getGradePoints()) : "N/A"
                    });
                }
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
            filterTranscriptStudents();

            allCourseLabels.clear();
            for (Course c : service.getAllCourses()) {
                allCourseLabels.add(c.getCourseCode() + " - " + c.getTitle());
            }
            populateCombo(cmbEnrollCourse, allCourseLabels);
        } catch (StudentRecordException ex) {
            showError(ex.getMessage());
        }
    }

    private void filterTranscriptStudents() {
        String q = txtTranscriptSearch == null ? "" : txtTranscriptSearch.getText();
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String item : allStudentLabels) {
            if (SearchUtil.matchesFuzzy(q, item)) {
                model.addElement(item);
            }
        }
        if (model.getSize() == 0) {
            model.addElement("(No matching student)");
        }
        cmbTranscriptStudent.setModel(model);
        cmbTranscriptStudent.setSelectedIndex(0);
    }

    private JComboBox<String> createSearchableComboBox(List<String> backingList) {
        JComboBox<String> combo = new JComboBox<>();
        combo.setEditable(true);
        combo.setPreferredSize(new Dimension(230, 34));
        Theme.styleComboBox(combo);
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

    private void filterComboBox(JComboBox<String> combo, List<String> backingList, String query) {
        DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
        for (String item : backingList) {
            if (SearchUtil.matchesFuzzy(query, item)) {
                model.addElement(item);
            }
        }
        combo.setModel(model);
        combo.getEditor().setItem(query);
        if (model.getSize() > 0 && query != null && !query.trim().isEmpty()) {
            combo.showPopup();
        } else {
            combo.hidePopup();
        }
    }

    private void populateCombo(JComboBox<String> combo, List<String> items) {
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
        showToast("Success", msg, false);
    }

    private void showError(String msg) {
        showToast("Invalid / Notice", msg, true);
    }

    /**
     * Instant, clean top-right pill notification (positioned away from bottom buttons, no slow animations).
     */
    private void showToast(String title, String message, boolean isError) {
        if (activeToast != null) {
            activeToast.dispose();
        }
        JWindow toast = new JWindow(this);
        activeToast = toast;
        toast.setBackground(new Color(0, 0, 0, 0));

        Color accent = isError ? Theme.DANGER_BTN : Theme.SUCCESS_BTN;
        JPanel card = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setColor(Theme.isDarkMode() ? new Color(17, 24, 39, 245) : new Color(15, 23, 42, 242));
                g2.fillRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.setColor(accent);
                g2.drawRoundRect(0, 0, w - 1, h - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(10, 14, 10, 14));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(isError ? "✕" : "✓", SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));
        iconLbl.setForeground(accent);
        iconLbl.setPreferredSize(new Dimension(24, 24));

        JLabel lblMsg = new JLabel("<html><body style='width:240px;color:#F8FAFC;'><b>" + title + ":</b> " + message + "</body></html>");
        lblMsg.setFont(Theme.FONT_SUBTITLE);

        JLabel btnClose = new JLabel("×");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnClose.setForeground(new Color(148, 163, 184));

        card.add(iconLbl, BorderLayout.WEST);
        card.add(lblMsg, BorderLayout.CENTER);
        card.add(btnClose, BorderLayout.EAST);

        toast.setContentPane(card);
        toast.pack();

        // Positioned at TOP-RIGHT (away from all bottom action buttons)
        Point loc = getLocationOnScreen();
        int targetX = loc.x + getWidth() - toast.getWidth() - 28;
        int targetY = loc.y + 88;
        toast.setLocation(targetX, targetY);
        toast.setVisible(true);

        Timer autoClose = new Timer(1500, e -> toast.dispose());
        autoClose.setRepeats(false);
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                autoClose.stop();
                toast.dispose();
            }
        });
        autoClose.start();
    }

    /**
     * Apple-style taller rounded pill sidebar navigation button with a colored icon box.
     */
    private static class NavButton extends JButton {
        private final Icons.Type iconType;
        private final Color iconColor;
        private final String cardKey;
        private boolean active = false;
        private boolean hovered = false;

        NavButton(String text, Icons.Type iconType, Color iconColor, String cardKey) {
            super(text);
            this.iconType = iconType;
            this.iconColor = iconColor;
            this.cardKey = cardKey;
            setFont(Theme.FONT_SEMIBOLD);
            setHorizontalAlignment(SwingConstants.LEFT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));
            setPreferredSize(new Dimension(218, 52));
            setBorder(new EmptyBorder(8, 50, 8, 14));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            updateColors();

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
            });
        }

        void setSelectedCard(String selectedKey) {
            this.active = cardKey.equals(selectedKey);
            updateColors();
            repaint();
        }

        private void updateColors() {
            Color fg = active ? Color.WHITE : (Theme.isDarkMode() ? new Color(226, 232, 240) : new Color(30, 41, 59));
            setForeground(fg);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            if (active) {
                g2.setColor(Theme.PRIMARY_BTN);
                g2.fillRoundRect(0, 0, w, h, 16, 16);
            } else if (hovered) {
                g2.setColor(Theme.isDarkMode() ? new Color(30, 41, 59) : new Color(226, 232, 240));
                g2.fillRoundRect(0, 0, w, h, 16, 16);
            } else {
                g2.setColor(Theme.isDarkMode() ? new Color(255, 255, 255, 10) : new Color(241, 245, 249, 170));
                g2.fillRoundRect(0, 0, w, h, 16, 16);
            }

            // Rounded colored icon box on the left
            int boxSize = 32;
            int bx = 10;
            int by = (h - boxSize) / 2;
            if (active) {
                g2.setColor(new Color(255, 255, 255, 48));
                g2.fillRoundRect(bx, by, boxSize, boxSize, 10, 10);
                Icons.of(iconType, 16, Color.WHITE).paintIcon(this, g2, bx + 8, by + 8);
            } else {
                g2.setColor(new Color(iconColor.getRed(), iconColor.getGreen(), iconColor.getBlue(),
                        Theme.isDarkMode() ? 52 : 34));
                g2.fillRoundRect(bx, by, boxSize, boxSize, 10, 10);
                Icons.of(iconType, 16, Theme.isDarkMode() ? iconColor.brighter() : iconColor)
                        .paintIcon(this, g2, bx + 8, by + 8);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
