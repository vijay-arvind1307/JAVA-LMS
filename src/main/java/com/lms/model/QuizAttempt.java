package com.lms.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "quiz_attempts")
public class QuizAttempt {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(nullable = false)
    private String subject;

    private int score;
    private int total;

    @Column(nullable = false)
    private String level;

    @Column(name = "date_time")
    private String dateTime;

    public QuizAttempt() {}

    public QuizAttempt(Long studentId, String subject, int score, int total, String level) {
        this.studentId = studentId;
        this.subject   = subject;
        this.score     = score;
        this.total     = total;
        this.level     = level;
        this.dateTime  = LocalDateTime.now().format(FMT);
    }

    public Long   getId()        { return id; }
    public Long   getStudentId() { return studentId; }
    public String getSubject()   { return subject; }
    public int    getScore()     { return score; }
    public int    getTotal()     { return total; }
    public String getLevel()     { return level; }
    public String getDateTime()  { return dateTime; }

    public void setId(Long id)              { this.id = id; }
    public void setStudentId(Long sid)       { this.studentId = sid; }
    public void setSubject(String subject)  { this.subject = subject; }
    public void setScore(int score)         { this.score = score; }
    public void setTotal(int total)         { this.total = total; }
    public void setLevel(String level)      { this.level = level; }
    public void setDateTime(String dt)      { this.dateTime = dt; }
}
