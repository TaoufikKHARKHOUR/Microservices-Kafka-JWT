
package ma.fpl.authentification.controller;

import jakarta.validation.Valid;

import ma.fpl.authentification.dto.LoginRequest;
import ma.fpl.authentification.dto.RefreshRequest;
import ma.fpl.authentification.dto.TokenResponse;
import ma.fpl.authentification.service.TokenService;

import org.springframework.http.HttpStatus;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class OAuth2Controller {

    private final AuthenticationManager authManager;
    private final TokenService tokens;

    public OAuth2Controller(
            AuthenticationManager authManager,
            TokenService tokens
    ) {
        this.authManager = authManager;
        this.tokens = tokens;
    }

    // 1. Authentification et génération des tokens
    @PostMapping("/login")
    public TokenResponse login(
            @Valid @RequestBody LoginRequest request
    ) {

        try {
            var authentication = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );

            UserDetails user =
                    (UserDetails) authentication.getPrincipal();

            return tokens.generate(user);

        } catch (AuthenticationException ex) {

            System.out.println("========== LOGIN ERROR ==========");
            System.out.println("Exception : " + ex.getClass().getName());
            System.out.println("Message   : " + ex.getMessage());
            System.out.println("=================================");

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Identifiants invalides"
            );
        }
    }

    // 2. Renouvellement des tokens
    @PostMapping("/refresh")
    public TokenResponse refresh(
            @Valid @RequestBody RefreshRequest request
    ) {

        return tokens.refresh(request.refreshToken());
    }
}
