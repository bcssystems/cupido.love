package com.corazonmio.cupido.domain.questionnaire.entity;

import java.util.UUID;

import com.corazonmio.cupido.domain.event.campaign.entity.Campaign;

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
@Table(name = "campaign_questions", uniqueConstraints = {
        @UniqueConstraint(name = "uq_campaign_questions_question", columnNames = { "campaign_id", "question_id" }),
        @UniqueConstraint(name = "uq_campaign_questions_order", columnNames = { "campaign_id", "display_order" })
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CampaignQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "campaign_question_id", nullable = false, updatable = false)
    private UUID campaignQuestionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "campaign_id", nullable = false, updatable = false)
    private Campaign campaign;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false, updatable = false)
    private Question question;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean required;

    public CampaignQuestion(Campaign campaign, Question question, int displayOrder, boolean required) {
        this.campaign = campaign;
        this.question = question;
        this.displayOrder = displayOrder;
        this.required = required;
    }
}
