package com.exam.onlineexam.repository;

import com.exam.onlineexam.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByExamId(Long examId);

    @Transactional
    void deleteByExamId(Long examId);

    Question findByExamIdAndQuestionTextIgnoreCase(Long examId, String questionText);
}
