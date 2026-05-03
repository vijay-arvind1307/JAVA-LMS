package com.lms.controller;

import com.lms.model.*;
import com.lms.service.*;
import com.lms.service.StudentService.QuizResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired private StudentService  studentService;
    @Autowired private FeedbackService feedbackService;
    @Autowired private FacultyService  facultyService;

    @Value("${lms.upload.dir:uploads}")
    private String uploadDir;

    // ── Join course ────────────────────────────────────────────────────────────

    @PostMapping("/{studentId}/join-course/{courseId}")
    public ResponseEntity<Map<String, Object>> joinCourse(
            @PathVariable Long studentId, @PathVariable int courseId) {
        studentService.joinCourse(studentId, courseId);
        return ResponseEntity.ok(Map.of(
            "message",   "Joined Course Successfully",
            "studentId", studentId,
            "courseId",  courseId
        ));
    }

    // ── My courses ─────────────────────────────────────────────────────────────

    @GetMapping("/{studentId}/courses")
    public ResponseEntity<List<Map<String, Object>>> getMyCourses(@PathVariable Long studentId) {
        return ResponseEntity.ok(
            studentService.getEnrolledCourses(studentId).stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("courseId",          c.getCourseId());
                    m.put("courseName",        c.getCourseName());
                    m.put("courseDescription", c.getCourseDescription());
                    m.put("scheduledSubject",  c.getScheduledSubject());
                    m.put("hasBooks",  c.getBookResources() != null && !c.getBookResources().isBlank());
                    m.put("hasVideos", c.getVideoResources() != null && !c.getVideoResources().isBlank());
                    return m;
                }).collect(Collectors.toList()));
    }

    // ── All courses (browse) ────────────────────────────────────────────────────

    @GetMapping("/all-courses")
    public ResponseEntity<List<Map<String, Object>>> getAllCourses() {
        return ResponseEntity.ok(
            facultyService.getAllCourses().stream()
                .map(c -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("courseId",          c.getCourseId());
                    m.put("courseName",        c.getCourseName());
                    m.put("courseDescription", c.getCourseDescription());
                    m.put("subjectTags",       c.getSubjectTags());
                    return m;
                }).collect(Collectors.toList()));
    }

    // ── Course resources (books & videos) ─────────────────────────────────────

    @GetMapping("/{studentId}/courses/{courseId}/resources")
    public ResponseEntity<Map<String, Object>> getCourseResources(
            @PathVariable Long studentId, @PathVariable int courseId) {
        Course c = facultyService.getCourseById(courseId);
        List<String> books  = parseBooks(c.getBookResources());
        List<Map<String, String>> videos = parseVideos(c.getVideoResources());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("courseId",    courseId);
        m.put("courseName",  c.getCourseName());
        m.put("description", c.getCourseDescription());
        m.put("books",       books);
        m.put("videos",      videos);
        return ResponseEntity.ok(m);
    }

    // ── Download book ──────────────────────────────────────────────────────────

    @GetMapping("/courses/{courseId}/books/{filename}")
    public ResponseEntity<Resource> downloadBook(
            @PathVariable int courseId,
            @PathVariable String filename) throws IOException {
        Path file = Paths.get(uploadDir, "courses", String.valueOf(courseId), "books", filename);
        Resource resource = new UrlResource(file.toUri());
        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }
        String contentType = Files.probeContentType(file);
        if (contentType == null) contentType = "application/octet-stream";
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.parseMediaType(contentType))
            .body(resource);
    }

    // ── Built-in quiz questions ────────────────────────────────────────────────

    @GetMapping("/{studentId}/quiz/{subject}/questions")
    public ResponseEntity<List<Map<String, Object>>> getQuizQuestions(
            @PathVariable Long studentId, @PathVariable String subject) {
        List<Question> bank = Question.getShuffledBank(subject.toUpperCase());
        List<Map<String, Object>> questions = new ArrayList<>();
        int num = 1;
        for (Question q : bank) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("displayNumber", num++);
            m.put("questionId",    q.getQuestionId());
            m.put("questionText",  q.getQuestionText());
            m.put("options",       q.getOptions());
            questions.add(m);
        }
        return ResponseEntity.ok(questions);
    }

    // ── Submit built-in quiz ───────────────────────────────────────────────────

    @PostMapping("/{studentId}/quiz/{subject}/submit")
    public ResponseEntity<Map<String, Object>> submitQuiz(
            @PathVariable Long studentId, @PathVariable String subject,
            @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> rawAnswers = (List<String>) body.get("answers");
        List<Character> answers = rawAnswers.stream()
            .map(s -> s.isEmpty() ? 'X' : s.toUpperCase().charAt(0))
            .collect(Collectors.toList());
        QuizResult result = studentService.attendSubjectQuiz(
            studentId, subject.toUpperCase(), answers);
        return ResponseEntity.ok(buildQuizResponse(result));
    }

    // ── Aiken quiz questions ───────────────────────────────────────────────────

    @GetMapping("/{studentId}/courses/{courseId}/aiken-quiz/{subject}/questions")
    public ResponseEntity<List<Map<String, Object>>> getAikenQuestions(
            @PathVariable Long studentId,
            @PathVariable int courseId,
            @PathVariable String subject) {
        List<AikenQuestion> bank =
            facultyService.getAikenQuestions(courseId, subject.toUpperCase());
        if (bank.isEmpty()) {
            throw new com.lms.exception.QuizNotScheduledException(
                "No Aiken quiz uploaded for " + subject + " in course " + courseId);
        }
        List<Map<String, Object>> questions = new ArrayList<>();
        int num = 1;
        for (AikenQuestion q : bank) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("displayNumber", num++);
            m.put("questionId",    q.getId());
            m.put("questionText",  q.getQuestionText());
            m.put("options",       new String[]{q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD()});
            questions.add(m);
        }
        return ResponseEntity.ok(questions);
    }

    // ── Submit Aiken quiz ──────────────────────────────────────────────────────

    @PostMapping("/{studentId}/courses/{courseId}/aiken-quiz/{subject}/submit")
    public ResponseEntity<Map<String, Object>> submitAikenQuiz(
            @PathVariable Long studentId,
            @PathVariable int courseId,
            @PathVariable String subject,
            @RequestBody Map<String, Object> body) {
        @SuppressWarnings("unchecked")
        List<String> answers = (List<String>) body.get("answers");
        QuizResult result = studentService.attendAikenQuiz(
            studentId, courseId, subject.toUpperCase(), answers);
        return ResponseEntity.ok(buildQuizResponse(result));
    }

    // ── Progress ───────────────────────────────────────────────────────────────

    @GetMapping("/{studentId}/progress")
    public ResponseEntity<Map<String, Object>> getProgress(@PathVariable Long studentId) {
        Progress p = studentService.getProgress(studentId);
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("studentId",    studentId);
        resp.put("attemptCount", p.getAttemptCount());
        resp.put("lastLevel",    p.getLastLevel());
        List<Map<String, Object>> attempts = p.getAttempts().stream()
            .map(a -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("subject",      a.getSubject());
                m.put("score",        a.getScore());
                m.put("total",        a.getTotal());
                m.put("level",        a.getLevel());
                m.put("dateTime",     a.getDateTime());
                m.put("subjectLevel", p.getSubjectLevel(a.getSubject()));
                return m;
            }).collect(Collectors.toList());
        resp.put("attempts", attempts);

        // Subject-level summary
        Map<String, Object> levels = new LinkedHashMap<>();
        for (QuizAttempt a : p.getAttempts()) {
            levels.put(a.getSubject(), p.getSubjectLevel(a.getSubject()));
        }
        resp.put("subjectLevels", levels);
        return ResponseEntity.ok(resp);
    }

    // ── Quiz history ───────────────────────────────────────────────────────────

    @GetMapping("/{studentId}/quiz-history")
    public ResponseEntity<List<Map<String, Object>>> getQuizHistory(@PathVariable Long studentId) {
        return ResponseEntity.ok(
            studentService.getQuizHistory(studentId).stream()
                .map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("subject",  a.getSubject());
                    m.put("score",    a.getScore());
                    m.put("total",    a.getTotal());
                    m.put("level",    a.getLevel());
                    m.put("dateTime", a.getDateTime());
                    return m;
                }).collect(Collectors.toList()));
    }

    // ── Attendance ─────────────────────────────────────────────────────────────

    @GetMapping("/{studentId}/attendance")
    public ResponseEntity<List<Map<String, Object>>> getMyAttendance(@PathVariable Long studentId) {
        return ResponseEntity.ok(
            studentService.getMyAttendance(studentId).stream()
                .map(a -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("courseId",   a.getCourseId());
                    m.put("courseName", a.getCourseName());
                    m.put("date",       a.getAttendanceDate());
                    m.put("status",     a.getStatus());
                    return m;
                }).collect(Collectors.toList()));
    }

    @GetMapping("/{studentId}/attendance/course/{courseId}/summary")
    public ResponseEntity<Map<String, Object>> getAttendanceSummary(
            @PathVariable Long studentId, @PathVariable int courseId) {
        return ResponseEntity.ok(studentService.getAttendanceSummary(studentId, courseId));
    }

    // ── Feedback ───────────────────────────────────────────────────────────────

    @PostMapping("/{studentId}/feedback")
    public ResponseEntity<Map<String, Object>> giveFeedback(
            @PathVariable Long studentId,
            @RequestBody Map<String, Object> body) {
        int    courseId = (int) body.get("courseId");
        String message  = (String) body.get("message");
        feedbackService.addFeedback(new Feedback(studentId, courseId, message));
        return ResponseEntity.ok(Map.of("message", "Feedback Submitted Successfully!"));
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private Map<String, Object> buildQuizResponse(QuizResult result) {
        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("subject",             result.subject());
        resp.put("score",               result.score());
        resp.put("total",               result.total());
        resp.put("level",               result.level());
        resp.put("currentSubjectLevel", result.currentSubjectLevel());
        resp.put("levelAdvanced",       result.levelAdvanced());
        List<Map<String, Object>> wrong = result.wrongAnswers().stream()
            .map(w -> Map.<String, Object>of(
                "questionText",  w.questionText(),
                "givenAnswer",   String.valueOf(w.givenAnswer()),
                "correctAnswer", String.valueOf(w.correctAnswer()),
                "options",       w.options()))
            .collect(Collectors.toList());
        resp.put("wrongAnswers", wrong);
        return resp;
    }

    private List<String> parseBooks(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.asList(raw.split(","));
    }

    private List<Map<String, String>> parseVideos(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        List<Map<String, String>> list = new ArrayList<>();
        for (String entry : raw.split(";;;")) {
            String[] parts = entry.split("\\|", 2);
            Map<String, String> m = new LinkedHashMap<>();
            m.put("title", parts.length > 0 ? parts[0] : "Video");
            m.put("url",   parts.length > 1 ? parts[1] : "");
            list.add(m);
        }
        return list;
    }
}
