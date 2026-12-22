package com.corazonmio.cupido.domain.matching.interaction;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.matching.interaction.entity.UserBlock;

public interface UserBlockRepository extends JpaRepository<UserBlock, UUID> {
    boolean existsByBlocker_UserIdAndBlocked_UserId(UUID blockerId, UUID blockedId);
}
