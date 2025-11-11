package com.example.hnjava.config.security;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Minimal unit test validating token signing and standard claims.
 * Adjust to your actual JwtTokenService / properties API if class names differ.
 */
public class JwtTokenServiceTest {

    @Test
    void should_sign_and_include_standard_claims() throws Exception {
        String b64 = Base64.getEncoder().encodeToString("this-is-a-32-bytes-secret-this-is-32".getBytes(StandardCharsets.UTF_8));
        var props = new JwtProperties();
        props.setSecretBase64(b64);
        props.setIssuer("hnjava");
        props.setAudience("api");
        props.setExpirationSeconds(3600);

        var svc = new JwtTokenService(props);

        String token = svc.generate("felipe", List.of("ROLE_USER"));

        var jwt = SignedJWT.parse(token);
        assertThat(jwt.getHeader().getAlgorithm()).isEqualTo(JWSAlgorithm.HS256);

        byte[] key = Base64.getDecoder().decode(b64);
        assertThat(jwt.verify(new MACVerifier(key))).isTrue();

        var claims = jwt.getJWTClaimsSet();
        assertThat(claims.getIssuer()).isEqualTo("hnjava");
        assertThat(claims.getAudience()).contains("api");
        assertThat(claims.getSubject()).isEqualTo("felipe");
        assertThat(claims.getExpirationTime().toInstant()).isAfter(Instant.now());

        Object roles = claims.getClaim("roles");
        assertThat(roles).isInstanceOf(List.class);
    }
}
