
package ma.fpl.authentification.service;

import ma.fpl.authentification.configuration.JwtKeyConfig;
import ma.fpl.authentification.dto.TokenResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtException;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final UserDetailsService users;

    private static final Duration ACCESS_DURATION =
            Duration.ofMinutes(15);

    private static final Duration REFRESH_DURATION =
            Duration.ofDays(7);

    public TokenService(
            JwtEncoder encoder,
            JwtDecoder decoder,
            UserDetailsService users
    ) {
        this.encoder = encoder;
        this.decoder = decoder;
        this.users = users;
    }

    // Génération d'une nouvelle paire de tokens
    public TokenResponse generate(UserDetails user) {

        String accessToken = sign(
                user,
                "access",
                ACCESS_DURATION
        );

        String refreshToken = sign(
                user,
                "refresh",
                REFRESH_DURATION
        );

        return new TokenResponse(
                "Bearer",
                accessToken,
                refreshToken,
                ACCESS_DURATION.toSeconds()
        );
    }

    // Renouvellement à partir d'un refresh token
    public TokenResponse refresh(String refreshToken) {

        Jwt jwt;

        try {
            jwt = decoder.decode(refreshToken);

        } catch (JwtException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Refresh token invalide ou expire",
                    ex
            );
        }

        // Vérifier le type du token
        if (!"refresh".equals(jwt.getClaimAsString("type"))) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Un refresh token est requis"
            );
        }

        // Vérifier l'audience
        if (!jwt.getAudience().contains("faculte-api")) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Audience invalide"
            );
        }

        try {
            UserDetails user =
                    users.loadUserByUsername(jwt.getSubject());

            // Générer une nouvelle paire de tokens
            return generate(user);

        } catch (UsernameNotFoundException ex) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Utilisateur introuvable",
                    ex
            );
        }
    }

    // Génération et signature d'un JWT RSA
    private String sign(
            UserDetails user,
            String type,
            Duration validity
    ) {

        Instant now = Instant.now();

        // Récupération des rôles sans le préfixe ROLE_
        List<String> roles = user.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replaceFirst("^ROLE_", ""))
                .toList();

        // Construction des claims JWT
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(JwtKeyConfig.ISSUER)
                .subject(user.getUsername())
                .audience(List.of("faculte-api"))
                .issuedAt(now)
                .expiresAt(now.plus(validity))
                .id(UUID.randomUUID().toString())
                .claim("roles", roles)
                .claim("type", type)
                .build();

        // Indiquer l'algorithme RS256 et le Key ID
        JwsHeader header = JwsHeader
                .with(SignatureAlgorithm.RS256)
                .keyId("faculte-key-1")
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
