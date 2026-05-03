# 🎓 College LMS – Enhanced Learning Management System
**Spring Boot 3.2 · SQLite · JPA · REST API · Maven · Thymeleaf**

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+

### Run
```bash
cd lms-enhanced
mvn spring-boot:run
```
Open: **http://localhost:8080**

---

## 👥 Default Test Accounts

Register manually on the login page, or use the REST API:

| Role    | Example ID | Name           |
|---------|-----------|----------------|
| Faculty | 1001      | Prof. Ravi     |
| Student | 2001      | Student Venky  |

---

## ✨ Features

### Faculty Features
| Feature | Description |
|---------|-------------|
| **Course Management** | Create courses with description, subject tags |
| **Book Upload** | Upload PDF/DOCX/PPT study materials per course |
| **Video Resources** | Add YouTube/Drive video links per course |
| **Aiken Quiz Upload** | Upload quiz questions in Aiken .txt format |
| **Schedule Quiz** | Schedule built-in (DS/DBMS/ES) or custom subject quizzes |
| **Attendance** | Mark daily attendance (Present/Absent) per course |
| **Excel Export** | Download Attendance Sheet and Marks Sheet as .xlsx |
| **Student Progress** | View all student quiz attempts and levels |
| **Feedback** | Read student feedback per course |

### Student Features
| Feature | Description |
|---------|-------------|
| **Course Enrollment** | Browse and join courses |
| **Resources** | Download books and watch videos |
| **Built-in Quiz** | Take 20-question quizzes in DS, DBMS, ES |
| **Aiken Quiz** | Take faculty-uploaded custom quizzes |
| **Wrong Answer Review** | See which answers were wrong after quiz |
| **Adaptive Progress** | Track Beginner → Intermediate → Advanced levels |
| **Attendance View** | See own attendance with percentage |
| **Feedback** | Submit course feedback |

---

## 📋 Aiken Format Guide

Save questions as a `.txt` file (UTF-8 encoding):

```
What is the capital of India?
A. Mumbai
B. Chennai
C. New Delhi
D. Kolkata
ANSWER: C

Which data structure uses LIFO order?
A. Queue
B. Stack
C. Tree
D. Graph
ANSWER: B
```

**Rules:**
- Question text on its own line (no letter/number prefix)
- Options must start with: A. B. C. D. (period or parenthesis)
- Answer line must be exactly: `ANSWER: X`
- Separate questions with a blank line

---

## 🌐 REST API Reference

### Auth
| Method | URL | Body |
|--------|-----|------|
| POST | `/api/auth/register` | `{userId, name, password, role}` |
| POST | `/api/auth/login` | `{userId, password}` |

### Faculty
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/faculty/courses` | Add course |
| GET  | `/api/faculty/courses` | List courses |
| POST | `/api/faculty/courses/{id}/schedule-subject-quiz/{subject}` | Schedule quiz |
| POST | `/api/faculty/courses/{id}/aiken-quiz/{subject}` | Upload Aiken file |
| POST | `/api/faculty/courses/{id}/aiken-quiz/{subject}/text` | Paste Aiken text |
| POST | `/api/faculty/courses/{id}/books` | Upload book file |
| POST | `/api/faculty/courses/{id}/videos` | Add video link |
| POST | `/api/faculty/attendance` | Mark attendance |
| GET  | `/api/faculty/attendance/course/{id}` | View attendance |
| GET  | `/api/faculty/export/attendance/{id}` | Download attendance Excel |
| GET  | `/api/faculty/export/marks/{id}` | Download marks Excel |
| GET  | `/api/faculty/students/progress` | All students progress |
| GET  | `/api/faculty/feedback` | All feedback |

### Student
| Method | URL | Description |
|--------|-----|-------------|
| POST | `/api/student/{id}/join-course/{cid}` | Join course |
| GET  | `/api/student/{id}/courses` | My courses |
| GET  | `/api/student/{id}/courses/{cid}/resources` | Course books & videos |
| GET  | `/api/student/{id}/quiz/{subject}/questions` | Built-in quiz questions |
| POST | `/api/student/{id}/quiz/{subject}/submit` | Submit built-in quiz |
| GET  | `/api/student/{id}/courses/{cid}/aiken-quiz/{sub}/questions` | Aiken questions |
| POST | `/api/student/{id}/courses/{cid}/aiken-quiz/{sub}/submit` | Submit Aiken quiz |
| GET  | `/api/student/{id}/progress` | My progress |
| GET  | `/api/student/{id}/attendance` | My attendance |
| GET  | `/api/student/{id}/attendance/course/{cid}/summary` | Attendance summary |
| POST | `/api/student/{id}/feedback` | Submit feedback |

---

## 🗂️ Project Structure

```
lms-enhanced/
├── pom.xml
└── src/main/
    ├── java/com/lms/
    │   ├── LmsApplication.java
    │   ├── controller/
    │   │   ├── AuthController.java
    │   │   ├── FacultyController.java
    │   │   ├── StudentController.java
    │   │   └── WebController.java
    │   ├── service/
    │   │   ├── AuthService.java
    │   │   ├── FacultyService.java
    │   │   ├── StudentService.java
    │   │   ├── FeedbackService.java
    │   │   └── ExcelExportService.java
    │   ├── model/
    │   │   ├── User.java, Faculty.java, Student.java
    │   │   ├── Course.java, Question.java
    │   │   ├── Progress.java, QuizAttempt.java
    │   │   ├── AikenQuestion.java, Attendance.java
    │   │   └── Feedback.java
    │   ├── repository/
    │   │   ├── UserRepository.java, StudentRepository.java
    │   │   ├── CourseRepository.java, FeedbackRepository.java
    │   │   ├── AttendanceRepository.java, QuizAttemptRepository.java
    │   │   └── AikenQuestionRepository.java
    │   └── exception/
    │       ├── GlobalExceptionHandler.java
    │       ├── ResourceNotFoundException.java
    │       ├── DuplicateUserException.java
    │       ├── InvalidLoginException.java
    │       └── QuizNotScheduledException.java
    └── resources/
        ├── application.properties
        └── templates/index.html
```

---

## 🧠 Adaptive Knowledge System

Students progress through 3 levels per subject:

| Level | Requirement |
|-------|-------------|
| **Beginner** | Starting level |
| **Intermediate** | Score Full Marks (20/20) once |
| **Advanced** | Score Full Marks 2 times |

---

## 💾 Database

SQLite file: `lms.db` (created automatically on first run)
All tables created via JPA `ddl-auto=update`
