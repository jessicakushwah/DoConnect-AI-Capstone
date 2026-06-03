package com.doconnect.repository;


import com.doconnect.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByTitleContainingIgnoreCaseOrBodyContainingIgnoreCaseOrderByCreatedAtDesc(String title, String body);
    List<Question> findAllByOrderByCreatedAtDesc();
    List<Question> findTop10ByOrderByScoreDesc();
}

