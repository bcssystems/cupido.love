package com.corazonmio.cupido.domain.partner;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.partner.entity.PartnerAnswer;

public interface PartnerAnswerRepository extends JpaRepository<PartnerAnswer, UUID> {
    Optional<PartnerAnswer> findByPair_PairIdAndRespondent_UserIdAndSubject_UserIdAndQuestion_QuestionId(
            UUID pairId, UUID respondentId, UUID subjectId, UUID questionId);
    List<PartnerAnswer> findByPair_PairId(UUID pairId);
}
