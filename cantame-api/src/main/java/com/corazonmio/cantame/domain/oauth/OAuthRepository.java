package com.corazonmio.cantame.domain.oauth;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.corazonmio.cantame.domain.oauth.entity.OAuthIdentity;

public interface OAuthRepository extends JpaRepository<OAuthIdentity, UUID> {
    OAuthIdentity findByProviderAndSubject(String provider, String subject);
}
