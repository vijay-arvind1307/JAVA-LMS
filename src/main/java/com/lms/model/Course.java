package com.lms.model;

import jakarta.persistence.*;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @Column(name = "course_id")
    private int courseId;

    @Column(name = "course_name", nullable = false)
    private String courseName;

    @Column(name = "course_description", length = 2000)
    private String courseDescription;

    /** Subject quiz scheduled for this course. Null if not yet scheduled. */
    @Column(name = "scheduled_subject")
    private String scheduledSubject;

    /** Comma-separated list of book file paths/names uploaded by faculty */
    @Column(name = "book_resources", length = 2000)
    private String bookResources;

    /** Comma-separated list of video URLs added by faculty */
    @Column(name = "video_resources", length = 2000)
    private String videoResources;

    /** Subject tags for this course e.g. DS,DBMS */
    @Column(name = "subject_tags", length = 500)
    private String subjectTags;

    public Course() {}

    public Course(int courseId, String courseName) {
        this.courseId   = courseId;
        this.courseName = courseName;
    }

    public int    getCourseId()          { return courseId; }
    public String getCourseName()        { return courseName; }
    public String getCourseDescription() { return courseDescription; }
    public String getScheduledSubject()  { return scheduledSubject; }
    public String getBookResources()     { return bookResources; }
    public String getVideoResources()    { return videoResources; }
    public String getSubjectTags()       { return subjectTags; }

    public void setCourseId(int id)                  { this.courseId = id; }
    public void setCourseName(String name)           { this.courseName = name; }
    public void setCourseDescription(String desc)    { this.courseDescription = desc; }
    public void setScheduledSubject(String sub)      { this.scheduledSubject = sub; }
    public void setBookResources(String books)       { this.bookResources = books; }
    public void setVideoResources(String videos)     { this.videoResources = videos; }
    public void setSubjectTags(String tags)          { this.subjectTags = tags; }

    public void showCourse() {
        System.out.println(courseId + " - " + courseName);
    }
}
