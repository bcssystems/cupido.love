package com.corazonmio.cupido.domain.partner.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.corazonmio.cupido.domain.identityaccess.user.entity.User;
import com.corazonmio.cupido.domain.questionnaire.entity.Question;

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
@Table(name = "partner_answers", uniqueConstraints = @UniqueConstraint(
        name = "uq_partner_answers_response",
        columnNames = { "pair_id", "respondent_user_id", "subject_user_id", "question_id" }))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PartnerAnswer {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "answer_id", nullable = false, updatable = false)
    private UUID answerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pair_id", nullable = false, updatable = false)
    private PartnerPair pair;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "respondent_user_id", nullable = false, updatable = false)
    private User respondent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_user_id", nullable = false, updatable = false)
    private User subject;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false, updatable = false)
    private Question question;

    @Column(name = "answer_value", nullable = false, columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String answerValue;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    public PartnerAnswer(PartnerPair pair, User respondent, User subject, Question question, String answerValue) {
        this.pair = pair;
        this.respondent = respondent;
        this.subject = subject;
        this.question = question;
        this.answerValue = answerValue;
    }

    public void updateValue(String answerValue) {
        this.answerValue = answerValue;
        this.updatedAt = Instant.now();
    }
}
