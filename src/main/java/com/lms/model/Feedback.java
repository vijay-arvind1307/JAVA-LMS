package com.lms.model;

import jakarta.persistence.*;

@Entity
@Table(name = "feedbacks")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id")
    private Long studentId;

    @Column(name = "course_id")
    private int courseId;

    @Column(nullable = false, length = 1000)
    private String message;

    public Feedback() {}

    public Feedback(Long studentId, int courseId, String message) {
        this.studentId = studentId;
        this.courseId  = courseId;
        this.message   = message;
    }

    public Long   getId()        { return id; }
    public Long   getStudentId() { return studentId; }
    public int    getCourseId()  { return courseId; }
    public String getMessage()   { return message; }

    public void setId(Long id)              { this.id = id; }
    public void setStudentId(Long sid)       { this.studentId = sid; }
    public void setCourseId(int cid)        { this.courseId = cid; }
    public void setMessage(String message)  { this.message = message; }

    public void showFeedback() {
        System.out.println("Student ID: " + studentId +
                " | Course ID: " + courseId +
                " | Feedback: "  + message);
    }
}
