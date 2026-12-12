

package ma.fpl.authentification.controller;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class JwkController {

    private final RSAKey rsaKey;

    public JwkController(RSAKey rsaKey) {
        this.rsaKey = rsaKey;
    }

    // Publication de la clé publique RSA
    @GetMapping("/.well-known/jwks.json")
    public Map<String, Object> keys() {

        return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();
    }
}
