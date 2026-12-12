
package ma.fpl.etudiantservice.config;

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

        // Récupérer la clé publique depuis le service Auth
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri(jwksUri)
                .build();

        // Accepter uniquement les access tokens
        OAuth2TokenValidator<Jwt> typeValidator =
                new JwtClaimValidator<>("type", "access"::equals);

        // Vérifier l'audience faculte-api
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

        // Vérifier signature, expiration, issuer,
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

        // Récupérer les rôles depuis le claim roles
        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter =
                new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter converter) throws Exception {

        return http

                // API REST sans session
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Définir les permissions des endpoints
                .authorizeHttpRequests(auth -> auth

                        // Swagger accessible sans authentification
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // ADMIN : consulter la liste des étudiants
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/etudiants"
                        ).hasRole("ADMIN")

                        // USER et ADMIN : consulter un étudiant par ID
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/etudiants/**"
                        ).authenticated()

                        // ADMIN : créer un étudiant
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/etudiants"
                        ).hasRole("ADMIN")

                        // ADMIN : modifier et supprimer
                        .requestMatchers(
                                "/api/etudiants/**"
                        ).hasRole("ADMIN")

                        // Refuser les autres routes
                        .anyRequest().denyAll()
                )

                // Activer la validation JWT
                .oauth2ResourceServer(oauth ->
                        oauth.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(converter)
                        )
                )

                .build();
    }
}
