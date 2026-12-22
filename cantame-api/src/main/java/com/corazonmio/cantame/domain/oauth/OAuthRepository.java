package com.corazonmio.cantame.domain.oauth;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corazonmio.cantame.domain.oauth.entity.OAuthIdentity;
import com.corazonmio.cantame.domain.oauth.enums.OAuthProvider;

public interface OAuthRepository extends JpaRepository<OAuthIdentity, UUID> {

    @EntityGraph(attributePaths = "user")
    Optional<OAuthIdentity> findByProviderAndSubject(OAuthProvider provider, String subject);
}
