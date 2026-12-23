package com.corazonmio.cupido.domain.questionnaire;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.corazonmio.cupido.domain.questionnaire.dto.request.QuestionOptionRequest;
import com.corazonmio.cupido.domain.questionnaire.entity.Question;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionCategory;
import com.corazonmio.cupido.domain.questionnaire.enums.QuestionType;

class QuestionTests {
    @Test
    void replacesEditableContentWithoutChangingTheStableIdentity() {
        Question question = new Question("favorite_food", "¿Cuál te gusta?", QuestionType.SINGLE_CHOICE,
                QuestionCategory.VALUES);
        UUID questionId = question.getQuestionId();
        question.addOption("pizza", "Pizza", 1);

        question.replaceContent("¿Qué prefieres compartir?", QuestionType.MULTIPLE_CHOICE,
                QuestionCategory.LIFESTYLE,
                List.of(new QuestionOptionRequest("music", "Música", 1),
                        new QuestionOptionRequest("travel", "Viajar", 2)));

        assertEquals(questionId, question.getQuestionId());
        assertEquals("¿Qué prefieres compartir?", question.getPrompt());
        assertEquals(QuestionType.MULTIPLE_CHOICE, question.getType());
        assertEquals(QuestionCategory.LIFESTYLE, question.getCategory());
        assertEquals(2, question.getOptions().size());
        assertEquals("music", question.getOptions().get(0).getKey());
    }
}
