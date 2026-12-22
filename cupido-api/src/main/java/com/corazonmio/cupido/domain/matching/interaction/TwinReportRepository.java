package com.corazonmio.cupido.domain.matching.interaction;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.matching.interaction.entity.TwinReport;

public interface TwinReportRepository extends JpaRepository<TwinReport, UUID> {
    Optional<TwinReport> findByMatch_MatchIdAndReporter_UserId(UUID matchId, UUID reporterId);
}
