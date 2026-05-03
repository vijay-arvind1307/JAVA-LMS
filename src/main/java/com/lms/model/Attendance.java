package com.lms.model;

import jakarta.persistence.*;


@Entity
@Table(name = "attendance")
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "student_name")
    private String studentName;

    @Column(name = "course_id", nullable = false)
    private int courseId;

    @Column(name = "course_name")
    private String courseName;

    @Column(name = "attendance_date", nullable = false)
    private String attendanceDate;

    @Column(nullable = false)
    private String status; // PRESENT / ABSENT

    public Attendance() {}

    public Attendance(Long studentId, String studentName, int courseId, String courseName,
                      String attendanceDate, String status) {
        this.studentId      = studentId;
        this.studentName    = studentName;
        this.courseId       = courseId;
        this.courseName     = courseName;
        this.attendanceDate = attendanceDate;
        this.status         = status;
    }

    public Long   getId()             { return id; }
    public Long   getStudentId()      { return studentId; }
    public String getStudentName()    { return studentName; }
    public int    getCourseId()       { return courseId; }
    public String getCourseName()     { return courseName; }
    public String getAttendanceDate() { return attendanceDate; }
    public String getStatus()         { return status; }

    public void setId(Long id)                    { this.id = id; }
    public void setStudentId(Long sid)             { this.studentId = sid; }
    public void setStudentName(String name)       { this.studentName = name; }
    public void setCourseId(int cid)              { this.courseId = cid; }
    public void setCourseName(String name)        { this.courseName = name; }
    public void setAttendanceDate(String date)    { this.attendanceDate = date; }
    public void setStatus(String status)          { this.status = status; }
}
