package com.corazonmio.cantame.domain.identityaccess.auth;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.corazonmio.cantame.domain.identityaccess.auth.entity.AuthSession;


public interface AuthSessionRepository extends JpaRepository<AuthSession, UUID> {
    @EntityGraph(attributePaths = "user")
    Optional<AuthSession> findByAuthSessionIdAndRevokedAtIsNull(UUID id);

    Optional<AuthSession> findByUser_UserIdAndRevokedAtIsNull(UUID userId);

    @Modifying
    @Query("""
            update AuthSession s
               set s.refreshHash = :newHash,
                   s.currentJti = :newJti,
                   s.expiresAt = :expiresAt,
                   s.updatedAt = :now
             where s.authSessionId = :id
               and s.revokedAt is null
               and s.refreshHash = :oldHash
            """)
    int rotate(@Param("id") UUID id,
               @Param("oldHash") String oldHash,
               @Param("newHash") String newHash,
               @Param("newJti") UUID newJti,
               @Param("expiresAt") Instant expiresAt,
               @Param("now") Instant now);

    @Modifying
    @Query("update AuthSession s set s.revokedAt = :now, s.updatedAt = :now where s.authSessionId = :id and s.revokedAt is null")
    int revoke(@Param("id") UUID id, @Param("now") Instant now);
}