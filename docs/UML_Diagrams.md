# UML Diagrams — Student Record System

## 1. UML Class Diagram

```mermaid
classDiagram
    direction TB

    class Gradable {
        <<interface>>
        +getNumericGrade() double
        +getLetterGrade() String
        +getGradePoints() double
        +isPassing(double passingThreshold) boolean
    }

    class Reportable {
        <<interface>>
        +generateReport() String
    }

    class Repository~T, ID~ {
        <<interface>>
        +save(T entity) void
        +update(T entity) void
        +findById(ID id) Optional~T~
        +findAll() List~T~
        +deleteById(ID id) boolean
    }

    class Person {
        <<abstract>>
        -String fullName
        -String email
        +Person(String fullName, String email)
        +getFullName() String
        +setFullName(String fullName) void
        +getEmail() String
        +setEmail(String email) void
        +getRoleDescription()* String
    }

    class Student {
        <<abstract>>
        -String studentId
        -String program
        -int yearLevel
        -List~Enrollment~ enrollments
        +Student(String studentId, String fullName, String email, String program, int yearLevel)
        +getStudentId() String
        +getProgram() String
        +getYearLevel() int
        +getEnrollments() List~Enrollment~
        +addEnrollment(Enrollment enrollment) void
        +getPassingGrade()* double
        +computeAcademicStanding(double gpa)* String
        +generateReport() String
    }

    class UndergraduateStudent {
        +UndergraduateStudent(String studentId, String fullName, String email, String program, int yearLevel)
        +getPassingGrade() double
        +computeAcademicStanding(double gpa) String
        +getRoleDescription() String
    }

    class GraduateStudent {
        +GraduateStudent(String studentId, String fullName, String email, String program, int yearLevel)
        +getPassingGrade() double
        +computeAcademicStanding(double gpa) String
        +getRoleDescription() String
    }

    class Course {
        -String courseCode
        -String title
        -int credits
        +Course(String courseCode, String title, int credits)
        +getCourseCode() String
        +getTitle() String
        +getCredits() int
    }

    class Enrollment {
        -int enrollmentId
        -String studentId
        -Course course
        -String semester
        -Double numericGrade
        +Enrollment(int enrollmentId, String studentId, Course course, String semester, Double numericGrade)
        +getNumericGrade() double
        +getLetterGrade() String
        +getGradePoints() double
        +isPassing(double passingThreshold) boolean
        +hasGrade() boolean
    }

    class GpaCalculator {
        +computeCumulativeGpa(List~Enrollment~ enrollments) double
        +computeSemesterGpa(List~Enrollment~ enrollments, String semester) double
        +toLetterGrade(double numericGrade) String
        +toGradePoints(double numericGrade) double
    }

    class StudentRecordService {
        -Repository~Student, String~ studentRepo
        -Repository~Course, String~ courseRepo
        -SqliteEnrollmentRepository enrollmentRepo
        -GpaCalculator gpaCalculator
        +registerStudent(Student student) void
        +updateStudent(Student student) void
        +deleteStudent(String studentId) void
        +addCourse(Course course) void
        +updateCourse(Course course) void
        +deleteCourse(String courseCode) void
        +enrollStudent(String studentId, String courseCode, String semester) Enrollment
        +recordGrade(int enrollmentId, double numericGrade) void
        +generateTranscript(String studentId) String
        +exportTranscriptToPdf(String studentId, Path targetPdfFile) Path
    }

    class SimplePdfExporter {
        +writeTextAsPdf(String text, Path targetFile)$ Path
    }

    class Theme {
        +init()$ void
        +createCard()$ JPanel
        +createButton(String text, Color bg, Color hover)$ JButton
        +createTable(DefaultTableModel model)$ JTable
    }

    class MainFrame {
        -StudentRecordService service
        +MainFrame(StudentRecordService service)
    }

    Person <|-- Student : extends
    Student <|-- UndergraduateStudent : extends
    Student <|-- GraduateStudent : extends
    Reportable <|.. Student : implements
    Gradable <|.. Enrollment : implements
    Student "1" o-- "0..*" Enrollment : has
    Enrollment "0..*" --> "1" Course : references
    StudentRecordService --> Repository : uses
    StudentRecordService --> GpaCalculator : uses
    StudentRecordService --> SimplePdfExporter : exports PDF
    MainFrame --> StudentRecordService : calls
    MainFrame --> Theme : styled by
```

---

## 2. Use Case Diagram (Optional Deliverable)

```mermaid
flowchart LR
    Actor["Registrar / Instructor"]

    subgraph System["Student Record System (Swing + SQLite)"]
        UC1(["Manage Students (Add / Edit / Search / Delete)"])
        UC2(["Manage Courses (Add / View / Delete)"])
        UC3(["Enroll Student in Course"])
        UC4(["Record & Update Grades"])
        UC5(["Compute Term & Cumulative GPA"])
        UC6(["Generate & Export Transcript Report"])
    end

    Actor --> UC1
    Actor --> UC2
    Actor --> UC3
    Actor --> UC4
    Actor --> UC5
    Actor --> UC6
    UC4 -.->|includes| UC5
    UC6 -.->|includes| UC5
```
