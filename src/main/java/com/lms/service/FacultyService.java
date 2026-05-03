package com.lms.service;

import com.lms.exception.ResourceNotFoundException;
import com.lms.model.*;
import com.lms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

@Service
public class FacultyService {

    @Autowired private CourseRepository       courseRepository;
    @Autowired private StudentRepository      studentRepository;
    @Autowired private AikenQuestionRepository aikenRepository;
    @Autowired private AttendanceRepository    attendanceRepository;

    @Value("${lms.upload.dir:uploads}")
    private String uploadDir;

    // ── Course management ─────────────────────────────────────────────────────

    @Transactional
    public Course addCourse(Course course) {
        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Course getCourseById(int courseId) {
        return courseRepository.findById(courseId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Course not found with ID: " + courseId));
    }

    // ── Quiz scheduling ───────────────────────────────────────────────────────

    @Transactional
    public Course scheduleQuiz(int courseId) {
        Course course = getCourseById(courseId);
        course.setScheduledSubject("MCQ");
        return courseRepository.save(course);
    }

    @Transactional
    public Course scheduleSubjectQuiz(int courseId, String subject) {
        subject = subject.toUpperCase();
        Course course = getCourseById(courseId);
        course.setScheduledSubject(subject);
        return courseRepository.save(course);
    }

    public boolean isSubjectQuizScheduled(String subject) {
        return courseRepository.findAll().stream()
            .anyMatch(c -> subject.equalsIgnoreCase(c.getScheduledSubject()));
    }

    public boolean isAikenQuizAvailable(int courseId, String subject) {
        return aikenRepository.existsByCourseIdAndSubject(courseId, subject.toUpperCase());
    }

    // ── Book resource upload ──────────────────────────────────────────────────

    @Transactional
    public String uploadBook(int courseId, MultipartFile file) throws IOException {
        Course course = getCourseById(courseId);
        Path dir = Paths.get(uploadDir, "courses", String.valueOf(courseId), "books");
        Files.createDirectories(dir);
        String filename = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        Path dest = dir.resolve(filename);
        file.transferTo(dest);

        String existing = course.getBookResources();
        String updated  = (existing == null || existing.isBlank())
            ? filename : existing + "," + filename;
        course.setBookResources(updated);
        courseRepository.save(course);
        return filename;
    }

    // ── Video resource add ────────────────────────────────────────────────────

    @Transactional
    public Course addVideoResource(int courseId, String videoUrl, String videoTitle) {
        Course course = getCourseById(courseId);
        String entry    = videoTitle + "|" + videoUrl;
        String existing = course.getVideoResources();
        String updated  = (existing == null || existing.isBlank())
            ? entry : existing + ";;;" + entry;
        course.setVideoResources(updated);
        return courseRepository.save(course);
    }

    // ── Aiken quiz upload ─────────────────────────────────────────────────────

    @Transactional
    public int uploadAikenQuiz(int courseId, String subject, String aikenContent) {
        subject = subject.toUpperCase();
        // Replace old questions for same course+subject
        aikenRepository.deleteByCourseIdAndSubject(courseId, subject);
        List<AikenQuestion> questions =
            Question.parseAikenFormat(aikenContent, courseId, subject);
        if (questions.isEmpty()) {
            throw new IllegalArgumentException(
                "No valid Aiken questions found. Check file format.");
        }
        aikenRepository.saveAll(questions);
        // Also schedule this subject on the course
        Course course = getCourseById(courseId);
        course.setScheduledSubject(subject);
        courseRepository.save(course);
        return questions.size();
    }

    public List<AikenQuestion> getAikenQuestions(int courseId, String subject) {
        return aikenRepository.findByCourseIdAndSubject(courseId, subject.toUpperCase());
    }

    // ── Attendance ────────────────────────────────────────────────────────────

    @Transactional
    public void markAttendance(int courseId, String date,
                               List<Long> presentIds, List<Long> absentIds) {
        Course course = getCourseById(courseId);
        for (Long sid : presentIds) {
            Student s = studentRepository.findById(sid).orElse(null);
            String name = s != null ? s.getUserName() : "Unknown";
            Attendance a = new Attendance(sid, name, courseId,
                course.getCourseName(), date, "PRESENT");
            attendanceRepository.save(a);
        }
        for (Long sid : absentIds) {
            Student s = studentRepository.findById(sid).orElse(null);
            String name = s != null ? s.getUserName() : "Unknown";
            Attendance a = new Attendance(sid, name, courseId,
                course.getCourseName(), date, "ABSENT");
            attendanceRepository.save(a);
        }
    }

    public List<Attendance> getAttendanceByCourse(int courseId) {
        return attendanceRepository.findByCourseId(courseId);
    }

    public List<Attendance> getAttendanceByDate(int courseId, String date) {
        return attendanceRepository.findByCourseIdAndAttendanceDate(courseId, date);
    }

    // ── Student management ────────────────────────────────────────────────────

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
}
