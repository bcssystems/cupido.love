package com.corazonmio.cupido.infrastructure.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import com.corazonmio.cupido.domain.identityaccess.auth.oauth.OAuthFailureHandler;
import com.corazonmio.cupido.domain.identityaccess.auth.oauth.OAuthSuccessHandler;
import com.corazonmio.cupido.domain.identityaccess.security.AuthJwtConverter;
import com.corazonmio.cupido.domain.identityaccess.security.CookieBearerTokenResolver;
import com.corazonmio.cupido.domain.identityaccess.token.TokenService;
import com.corazonmio.cupido.infrastructure.http.RestAuthenticationEntryPoint;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http,
            TokenService tokenService,
            CookieBearerTokenResolver tokenResolver,
            AuthJwtConverter jwtConverter,
            RestAuthenticationEntryPoint entryPoint,
            OAuthFailureHandler oAuthFailureHandler,
            OAuthSuccessHandler oAuthSuccessHandler,
            @Value("${app.security.csrf.enabled:true}") boolean csrfEnabled
        ) throws Exception {
        if (csrfEnabled) {
            http.csrf(csrf -> csrf.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()));
        } else {
            http.csrf(csrf -> csrf.disable());
        }
        return http
            .cors(Customizer.withDefaults())
            .headers(headers -> headers
                .contentTypeOptions(Customizer.withDefaults())
                .frameOptions(frame -> frame.deny())
                .referrerPolicy(referrer -> referrer.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                .permissionsPolicy(policy -> policy.policy("camera=(), microphone=(), geolocation=()")))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/health", "/api/v1/auth/**", "/api/v1/invitations/**", "/oauth2/**", "/login/oauth2/**").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth -> oauth
                .bearerTokenResolver(tokenResolver)
                .authenticationEntryPoint(entryPoint)
                .accessDeniedHandler(entryPoint)
                .jwt(jwt -> jwt
                    .decoder(tokenService.accessDecoder())
                    .jwtAuthenticationConverter(jwtConverter)))
            .oauth2Login(oauth -> oauth
                .loginPage("/oauth2/authorization/google")
                .successHandler(oAuthSuccessHandler)
                .failureHandler(oAuthFailureHandler))
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(entryPoint)
                .accessDeniedHandler(entryPoint))
            .build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(CorsProperties props) {
        var config = new CorsConfiguration();
        config.setAllowedOrigins(props.allowedOrigins());
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-XSRF-TOKEN"));
        config.setExposedHeaders(List.of("X-XSRF-TOKEN"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
