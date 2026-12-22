package com.corazonmio.cupido.domain.questionnaire.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "question_options", uniqueConstraints = @UniqueConstraint(
        name = "uq_question_options_key", columnNames = { "question_id", "option_key" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionOption {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "option_id", nullable = false, updatable = false)
    private UUID optionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false, updatable = false)
    private Question question;

    @Column(name = "option_key", nullable = false)
    private String key;

    @Column(nullable = false)
    private String label;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public QuestionOption(Question question, String key, String label, int sortOrder) {
        this.question = question;
        this.key = key;
        this.label = label;
        this.sortOrder = sortOrder;
    }
}
