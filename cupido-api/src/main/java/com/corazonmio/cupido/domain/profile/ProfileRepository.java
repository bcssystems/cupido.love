package com.corazonmio.cupido.domain.profile;

import java.util.Optional;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cupido.domain.profile.entity.UserProfile;

public interface ProfileRepository extends JpaRepository<UserProfile, UUID> {
    @EntityGraph(attributePaths = "preferredGenders")
    Optional<UserProfile> findByUser_UserId(UUID userId);

    @EntityGraph(attributePaths = "user")
    List<UserProfile> findByUser_UserIdIn(Collection<UUID> userIds);
}
