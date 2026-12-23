package com.corazonmio.cupido.domain.questionnaire.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;
import com.corazonmio.cupido.domain.questionnaire.dto.request.QuestionOptionRequest;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "questions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Question {
    @Id
    @Column(name = "question_id", nullable = false, updatable = false)
    private UUID questionId;

    @Column(nullable = false, unique = true, updatable = false)
    private String code;

    @Column(nullable = false)
    private String prompt;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionCategory category;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<QuestionOption> options = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Question(String code, String prompt, QuestionType type, QuestionCategory category) {
        this.questionId = UUID.randomUUID();
        this.code = code;
        this.prompt = prompt;
        this.type = type;
        this.category = category;
    }

    public void addOption(String key, String label, int sortOrder) {
        options.add(new QuestionOption(this, key, label, sortOrder));
    }

    public void replaceContent(String prompt, QuestionType type, QuestionCategory category,
            List<QuestionOptionRequest> newOptions) {
        this.prompt = prompt;
        this.type = type;
        this.category = category;
        this.options.clear();
        for (QuestionOptionRequest option : newOptions) {
            addOption(option.key().trim().toLowerCase(), option.label().trim(), option.sortOrder());
        }
    }
}
