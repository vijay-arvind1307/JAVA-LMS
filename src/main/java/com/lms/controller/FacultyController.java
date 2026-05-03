package com.lms.controller;

import com.lms.model.*;
import com.lms.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/faculty")
public class FacultyController {

    @Autowired private FacultyService     facultyService;
    @Autowired private FeedbackService    feedbackService;
    @Autowired private ExcelExportService excelService;

    // ── Courses ───────────────────────────────────────────────────────────────

    @PostMapping("/courses")
    public ResponseEntity<Map<String, Object>> addCourse(@RequestBody Map<String, Object> body) {
        int    cid   = (int) body.get("courseId");
        String name  = (String) body.get("courseName");
        String desc  = (String) body.getOrDefault("courseDescription", "");
        String tags  = (String) body.getOrDefault("subjectTags", "");
        Course c     = new Course(cid, name);
        c.setCourseDescription(desc);
        c.setSubjectTags(tags);
        Course saved = facultyService.addCourse(c);
        return ResponseEntity.ok(Map.of(
            "message",    "Course Added: " + saved.getCourseName(),
            "courseId",   saved.getCourseId(),
            "courseName", saved.getCourseName()
        ));
    }

    @GetMapping("/courses")
    public ResponseEntity<List<Map<String, Object>>> getCourses() {
        List<Map<String, Object>> result = facultyService.getAllCourses().stream()
            .map(c -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("courseId",          c.getCourseId());
                m.put("courseName",        c.getCourseName());
                m.put("courseDescription", c.getCourseDescription());
                m.put("scheduledSubject",  c.getScheduledSubject());
                m.put("subjectTags",       c.getSubjectTags());
                m.put("hasBooks",  c.getBookResources() != null && !c.getBookResources().isBlank());
                m.put("hasVideos", c.getVideoResources() != null && !c.getVideoResources().isBlank());
                return m;
            }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // ── Quiz scheduling ───────────────────────────────────────────────────────

    @PostMapping("/courses/{courseId}/schedule-quiz")
    public ResponseEntity<Map<String, Object>> scheduleQuiz(@PathVariable int courseId) {
        Course c = facultyService.scheduleQuiz(courseId);
        return ResponseEntity.ok(Map.of(
            "message",  "Quiz Scheduled for course " + courseId,
            "courseId", c.getCourseId()
        ));
    }

    @PostMapping("/courses/{courseId}/schedule-subject-quiz/{subject}")
    public ResponseEntity<Map<String, Object>> scheduleSubjectQuiz(
            @PathVariable int courseId, @PathVariable String subject) {
        Course c = facultyService.scheduleSubjectQuiz(courseId, subject.toUpperCase());
        return ResponseEntity.ok(Map.of(
            "message",  "Subject Quiz scheduled: " + subject.toUpperCase() + " for Course " + courseId,
            "courseId", c.getCourseId(),
            "subject",  subject.toUpperCase()
        ));
    }

    // ── Aiken quiz upload ─────────────────────────────────────────────────────

    /**
     * POST /api/faculty/courses/{courseId}/aiken-quiz/{subject}
     * Multipart: file = .txt file in Aiken format
     */
    @PostMapping("/courses/{courseId}/aiken-quiz/{subject}")
    public ResponseEntity<Map<String, Object>> uploadAikenQuiz(
            @PathVariable int courseId,
            @PathVariable String subject,
            @RequestParam("file") MultipartFile file) throws IOException {
        String content = new String(file.getBytes(), StandardCharsets.UTF_8);
        int count = facultyService.uploadAikenQuiz(courseId, subject, content);
        return ResponseEntity.ok(Map.of(
            "message",        count + " questions uploaded for " + subject.toUpperCase(),
            "courseId",       courseId,
            "subject",        subject.toUpperCase(),
            "questionCount",  count
        ));
    }

    /** POST /api/faculty/courses/{courseId}/aiken-quiz/{subject}/text  – paste text directly */
    @PostMapping("/courses/{courseId}/aiken-quiz/{subject}/text")
    public ResponseEntity<Map<String, Object>> uploadAikenText(
            @PathVariable int courseId,
            @PathVariable String subject,
            @RequestBody Map<String, String> body) {
        String content = body.get("content");
        int count = facultyService.uploadAikenQuiz(courseId, subject, content);
        return ResponseEntity.ok(Map.of(
            "message",        count + " questions uploaded for " + subject.toUpperCase(),
            "courseId",       courseId,
            "subject",        subject.toUpperCase(),
            "questionCount",  count
        ));
    }

    // ── Book upload ───────────────────────────────────────────────────────────

    @PostMapping("/courses/{courseId}/books")
    public ResponseEntity<Map<String, Object>> uploadBook(
            @PathVariable int courseId,
            @RequestParam("file") MultipartFile file) throws IOException {
        String filename = facultyService.uploadBook(courseId, file);
        return ResponseEntity.ok(Map.of(
            "message",  "Book uploaded: " + filename,
            "filename", filename,
            "courseId", courseId
        ));
    }

    // ── Video add ─────────────────────────────────────────────────────────────

    @PostMapping("/courses/{courseId}/videos")
    public ResponseEntity<Map<String, Object>> addVideo(
            @PathVariable int courseId,
            @RequestBody Map<String, String> body) {
        String url   = body.get("videoUrl");
        String title = body.getOrDefault("videoTitle", "Video");
        facultyService.addVideoResource(courseId, url, title);
        return ResponseEntity.ok(Map.of(
            "message",  "Video added: " + title,
            "courseId", courseId
        ));
    }

    // ── Course resources view ─────────────────────────────────────────────────

    @GetMapping("/courses/{courseId}/resources")
    public ResponseEntity<Map<String, Object>> getCourseResources(@PathVariable int courseId) {
        Course c = facultyService.getCourseById(courseId);
        List<String> books  = parseBooks(c.getBookResources());
        List<Map<String, String>> videos = parseVideos(c.getVideoResources());
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("courseId",    courseId);
        m.put("courseName",  c.getCourseName());
        m.put("books",       books);
        m.put("videos",      videos);
        return ResponseEntity.ok(m);
    }

    // ── Attendance ────────────────────────────────────────────────────────────

    @PostMapping("/attendance")
    public ResponseEntity<Map<String, Object>> markAttendance(
            @RequestBody Map<String, Object> body) {
        int    courseId   = (int) body.get("courseId");
        String date       = (String) body.get("date");
        @SuppressWarnings("unchecked")
        List<Long> present = (List<Long>) body.get("presentIds");
        @SuppressWarnings("unchecked")
        List<Long> absent  = (List<Long>) body.get("absentIds");
        facultyService.markAttendance(courseId, date,
            present != null ? present : List.of(),
            absent  != null ? absent  : List.of());
        return ResponseEntity.ok(Map.of("message", "Attendance recorded for " + date));
    }

    @GetMapping("/attendance/course/{courseId}")
    public ResponseEntity<List<Map<String, Object>>> getAttendanceByCourse(
            @PathVariable int courseId) {
        List<Map<String, Object>> rows = facultyService.getAttendanceByCourse(courseId).stream()
            .map(a -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("studentId",   a.getStudentId());
                m.put("studentName", a.getStudentName());
                m.put("date",        a.getAttendanceDate());
                m.put("status",      a.getStatus());
                return m;
            }).collect(Collectors.toList());
        return ResponseEntity.ok(rows);
    }

    // ── Export Excel ──────────────────────────────────────────────────────────

    @GetMapping("/export/attendance/{courseId}")
    public ResponseEntity<byte[]> exportAttendance(@PathVariable int courseId) throws IOException {
        byte[] data = excelService.exportAttendanceSheet(courseId);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=attendance_course_" + courseId + ".xlsx")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(data);
    }

    @GetMapping("/export/marks/{courseId}")
    public ResponseEntity<byte[]> exportMarks(@PathVariable int courseId) throws IOException {
        byte[] data = excelService.exportMarksSheet(courseId);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=marks_course_" + courseId + ".xlsx")
            .contentType(MediaType.parseMediaType(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            .body(data);
    }

    // ── Student progress ──────────────────────────────────────────────────────

    @GetMapping("/students/progress")
    public ResponseEntity<List<Map<String, Object>>> viewStudentProgress() {
        List<Map<String, Object>> result = facultyService.getAllStudents().stream()
            .map(s -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("studentId", s.getUserId());
                m.put("name",      s.getUserName());
                Progress p = s.getProgress();
                if (p != null) {
                    m.put("attempts",     p.getAttempts().stream().map(a -> {
                        Map<String, Object> am = new LinkedHashMap<>();
                        am.put("subject",  a.getSubject());
                        am.put("score",    a.getScore());
                        am.put("total",    a.getTotal());
                        am.put("level",    a.getLevel());
                        am.put("dateTime", a.getDateTime());
                        return am;
                    }).collect(Collectors.toList()));
                    m.put("attemptCount", p.getAttemptCount());
                    m.put("lastLevel",    p.getLastLevel());
                } else {
                    m.put("attempts", List.of());
                }
                return m;
            }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    // ── Feedback ──────────────────────────────────────────────────────────────

    @GetMapping("/feedback")
    public ResponseEntity<List<Map<String, Object>>> viewAllFeedback() {
        return ResponseEntity.ok(
            feedbackService.getAllFeedback().stream()
                .map(f -> Map.<String, Object>of(
                    "studentId", f.getStudentId(),
                    "courseId",  f.getCourseId(),
                    "message",   f.getMessage()))
                .collect(Collectors.toList()));
    }

    @GetMapping("/feedback/course/{courseId}")
    public ResponseEntity<List<Map<String, Object>>> viewFeedbackByCourse(
            @PathVariable int courseId) {
        return ResponseEntity.ok(
            feedbackService.getFeedbackByCourse(courseId).stream()
                .map(f -> Map.<String, Object>of(
                    "studentId", f.getStudentId(),
                    "courseId",  f.getCourseId(),
                    "message",   f.getMessage()))
                .collect(Collectors.toList()));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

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
