package com.lms.repository;

import com.lms.model.AikenQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AikenQuestionRepository extends JpaRepository<AikenQuestion, Long> {
    List<AikenQuestion> findByCourseIdAndSubject(int courseId, String subject);
    List<AikenQuestion> findByCourseId(int courseId);
    void deleteByCourseIdAndSubject(int courseId, String subject);
    boolean existsByCourseIdAndSubject(int courseId, String subject);
}
