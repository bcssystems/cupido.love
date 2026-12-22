package com.corazonmio.cupido.domain.questionnaire;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.questionnaire.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, UUID> {
    boolean existsByCode(String code);
    Optional<Question> findByQuestionIdAndActiveTrue(UUID questionId);
    List<Question> findByActiveTrueOrderByCodeAsc();
}
