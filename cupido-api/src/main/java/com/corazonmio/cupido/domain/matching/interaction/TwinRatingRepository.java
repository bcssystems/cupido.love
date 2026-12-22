package com.corazonmio.cupido.domain.matching.interaction;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.matching.interaction.entity.TwinRating;

public interface TwinRatingRepository extends JpaRepository<TwinRating, UUID> {
    Optional<TwinRating> findByMatch_MatchIdAndRater_UserId(UUID matchId, UUID raterId);
}
