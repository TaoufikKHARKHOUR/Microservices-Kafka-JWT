
package ma.fpl.authentification.configuration;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Configuration
public class JwtKeyConfig {

    public static final String ISSUER = "http://localhost:9000";

    // Chargement des deux clés RSA depuis les fichiers PEM
    @Bean
    public RSAKey rsaKey(
            @Value("${rsa.public-key}") Resource publicResource,
            @Value("${rsa.private-key}") Resource privateResource
    ) throws Exception {

        KeyFactory factory = KeyFactory.getInstance("RSA");

        RSAPublicKey publicKey = (RSAPublicKey) factory.generatePublic(
                new X509EncodedKeySpec(readPem(publicResource))
        );

        RSAPrivateKey privateKey = (RSAPrivateKey) factory.generatePrivate(
                new PKCS8EncodedKeySpec(readPem(privateResource))
        );

        return new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID("faculte-key-1")
                .build();
    }

    // Lecture et décodage du contenu PEM
    private static byte[] readPem(Resource resource) throws Exception {

        String pem;

        try (InputStream input = resource.getInputStream()) {
            pem = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }

        String base64 = pem
                .replaceAll("-----BEGIN [A-Z ]+-----", "")
                .replaceAll("-----END [A-Z ]+-----", "")
                .replaceAll("\\s", "");

        return Base64.getDecoder().decode(base64);
    }

    // Signature des JWT avec la clé privée
    @Bean
    public JwtEncoder jwtEncoder(RSAKey rsaKey) {

        JWKSource<SecurityContext> jwkSource =
                new ImmutableJWKSet<>(new JWKSet(rsaKey));

        return new NimbusJwtEncoder(jwkSource);
    }

    // Vérification de la signature, de l'expiration et de l'issuer
    @Bean
    public JwtDecoder jwtDecoder(RSAKey rsaKey) throws Exception {

        NimbusJwtDecoder decoder =
                NimbusJwtDecoder
                        .withPublicKey(rsaKey.toRSAPublicKey())
                        .build();

        decoder.setJwtValidator(
                JwtValidators.createDefaultWithIssuer(ISSUER)
        );

        return decoder;
    }
}
