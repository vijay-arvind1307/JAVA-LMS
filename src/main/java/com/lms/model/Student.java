package com.lms.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("Student")
public class Student extends User {

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "student_courses", joinColumns = @JoinColumn(name = "student_id"), inverseJoinColumns = @JoinColumn(name = "course_id"))
    private List<Course> courses = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JoinColumn(name = "progress_id")
    private Progress progress;

    public Student() {
    }

    public Student(Long id, String name, String password) {
        super(id, name, password);
        this.progress = new Progress(id);
    }

    public void joinCourse(Course course) {
        courses.add(course);
    }

    public Course[] getCourses() {
        return courses.toArray(new Course[0]);
    }

    public List<Course> getCourseList() {
        return courses;
    }

    public int getCourseCount() {
        return courses.size();
    }

    public Progress getProgress() {
        return progress;
    }

    public void setProgress(Progress p) {
        this.progress = p;
    }

    public void setCourses(List<Course> c) {
        this.courses = c;
    }
}
