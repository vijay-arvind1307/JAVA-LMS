package com.lms.service;

import com.lms.exception.QuizNotScheduledException;
import com.lms.exception.ResourceNotFoundException;
import com.lms.model.*;
import com.lms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class StudentService {

    @Autowired private StudentRepository      studentRepository;
    @Autowired private AttendanceRepository   attendanceRepository;
    @Autowired private FacultyService         facultyService;

    // ── Join course ────────────────────────────────────────────────────────────

    @Transactional
    public Student joinCourse(Long studentId, int courseId) {
        Student student = getStudent(studentId);
        Course  course  = facultyService.getCourseById(courseId);
        boolean alreadyJoined = student.getCourseList().stream()
            .anyMatch(c -> c.getCourseId() == courseId);
        if (!alreadyJoined) {
            student.joinCourse(course);
            studentRepository.save(student);
        }
        return student;
    }

    // ── View enrolled courses ──────────────────────────────────────────────────

    public List<Course> getEnrolledCourses(Long studentId) {
        return Arrays.asList(getStudent(studentId).getCourses());
    }

    // ── Attend built-in subject quiz (DS / DBMS / ES) ─────────────────────────

    @Transactional
    public QuizResult attendSubjectQuiz(Long studentId, String subject, List<Character> answers) {
        if (!facultyService.isSubjectQuizScheduled(subject)) {
            throw new QuizNotScheduledException(
                "No quiz scheduled for " + subject + " yet. Please wait for your faculty.");
        }

        Student        student = getStudent(studentId);
        List<Question> bank    = Question.getShuffledBank(subject);

        if (bank.isEmpty()) {
            throw new ResourceNotFoundException(
                "No questions available for subject: " + subject);
        }

        int score = 0;
        List<WrongAnswer> wrongAnswers = new ArrayList<>();

        for (int i = 0; i < bank.size(); i++) {
            Question q   = bank.get(i);
            char     ans = (i < answers.size())
                           ? Character.toUpperCase(answers.get(i)) : 'X';
            int      mark = q.evaluate(ans);
            score += mark;
            if (mark == 0) {
                wrongAnswers.add(new WrongAnswer(
                    q.getQuestionText(), ans, q.getCorrectOption(), q.getOptions()));
            }
        }

        String level = Question.getPerformanceLevel(score);
        return recordAndReturn(student, subject, score, bank.size(), level, wrongAnswers);
    }

    // ── Attend Aiken (faculty-uploaded) quiz ──────────────────────────────────

    @Transactional
    public QuizResult attendAikenQuiz(Long studentId, int courseId,
                                      String subject, List<String> answers) {
        List<AikenQuestion> bank =
            facultyService.getAikenQuestions(courseId, subject.toUpperCase());

        if (bank.isEmpty()) {
            throw new QuizNotScheduledException(
                "No Aiken quiz uploaded for subject: " + subject +
                " in course " + courseId + ". Ask your faculty to upload one.");
        }

        Student student = getStudent(studentId);
        int score = 0;
        List<WrongAnswer> wrongAnswers = new ArrayList<>();

        for (int i = 0; i < bank.size(); i++) {
            AikenQuestion q   = bank.get(i);
            String        ans = (i < answers.size()) ? answers.get(i).trim() : "X";
            int           mark = q.evaluate(ans);
            score += mark;
            if (mark == 0) {
                wrongAnswers.add(new WrongAnswer(
                    q.getQuestionText(),
                    ans.isEmpty() ? 'X' : ans.toUpperCase().charAt(0),
                    q.getCorrectAnswer().charAt(0),
                    q.getOptionsArray()));
            }
        }

        String level = Question.getPerformanceLevel(
            (int) Math.round((double) score / bank.size() * 20));
        return recordAndReturn(student, subject, score, bank.size(), level, wrongAnswers);
    }

    // ── Shared record logic ────────────────────────────────────────────────────

    private QuizResult recordAndReturn(Student student, String subject,
                                        int score, int total, String level,
                                        List<WrongAnswer> wrongAnswers) {
        Progress progress = student.getProgress();
        if (progress == null) {
            progress = new Progress(student.getUserId());
            student.setProgress(progress);
        }
        progress.recordQuizResult(subject, score, level);
        boolean advanced = progress.advanceLevelIfEarned(subject);
        studentRepository.save(student);

        return new QuizResult(subject, score, total, level,
            progress.getSubjectLevel(subject), advanced, wrongAnswers);
    }

    // ── Progress ───────────────────────────────────────────────────────────────

    public Progress getProgress(Long studentId) {
        return getStudent(studentId).getProgress();
    }

    public List<QuizAttempt> getQuizHistory(Long studentId) {
        Progress p = getProgress(studentId);
        return (p != null) ? p.getAttempts() : Collections.emptyList();
    }

    // ── Attendance for student ─────────────────────────────────────────────────

    public List<Attendance> getMyAttendance(Long studentId) {
        return attendanceRepository.findByStudentId(studentId);
    }

    public Map<String, Object> getAttendanceSummary(Long studentId, int courseId) {
        List<Attendance> records =
            attendanceRepository.findByStudentIdAndCourseId(studentId, courseId);
        long total   = records.size();
        long present = records.stream().filter(a -> "PRESENT".equals(a.getStatus())).count();
        double pct   = total > 0 ? Math.round((present * 100.0) / total) : 0;
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("total", total);
        m.put("present", present);
        m.put("absent", total - present);
        m.put("percentage", pct);
        return m;
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    public Student getStudent(Long studentId) {
        return studentRepository.findById(studentId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Student not found with ID: " + studentId));
    }

    // ── DTOs ──────────────────────────────────────────────────────────────────

    public record QuizResult(
        String  subject,
        int     score,
        int     total,
        String  level,
        String  currentSubjectLevel,
        boolean levelAdvanced,
        List<WrongAnswer> wrongAnswers
    ) {}

    public record WrongAnswer(
        String   questionText,
        char     givenAnswer,
        char     correctAnswer,
        String[] options
    ) {}
}
