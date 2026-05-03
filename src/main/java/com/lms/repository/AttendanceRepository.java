package com.lms.repository;

import com.lms.model.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByCourseId(int courseId);
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByCourseIdAndAttendanceDate(int courseId, String date);
    List<Attendance> findByStudentIdAndCourseId(Long studentId, int courseId);
}
