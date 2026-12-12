
package com.fpl.filiereservice2.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${security.jwks-uri}") String jwksUri,
            @Value("${security.issuer}") String issuer) {

        // Récupération de la clé publique depuis le serveur Auth
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(jwksUri)
                .build();

        // Vérification du type de token : access uniquement
        OAuth2TokenValidator<Jwt> typeValidator =
                new JwtClaimValidator<>("type", "access"::equals);

        // Vérification de l'audience : faculte-api
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {
            if (jwt.getAudience().contains("faculte-api")) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Audience invalide : faculte-api attendue",
                            null
                    )
            );
        };

        // Vérification de la signature, expiration, issuer,
        // type et audience
        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        JwtValidators.createDefaultWithIssuer(issuer),
                        typeValidator,
                        audienceValidator
                )
        );

        return decoder;
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        // Lecture des rôles dans le claim "roles"
        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter converter) throws Exception {

        return http

                // API REST sans session et sans formulaire de connexion
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Règles d'autorisation
                .authorizeHttpRequests(auth -> auth

                        // Swagger accessible sans JWT
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // ADMIN : liste des filières
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/filieres"
                        ).hasRole("ADMIN")

                        // Tout utilisateur authentifié :
                        // consultation d'une filière par ID
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/filieres/**"
                        ).authenticated()

                        // ADMIN : création
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/filieres"
                        ).hasRole("ADMIN")

                        // ADMIN : modification et suppression
                        .requestMatchers(
                                "/api/filieres/**"
                        ).hasRole("ADMIN")

                        // Toutes les autres routes sont refusées
                        .anyRequest().denyAll()
                )

                // Activation du serveur de ressources JWT
                .oauth2ResourceServer(oauth ->
                        oauth.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(converter)
                        )
                )

                .build();
    }
}
