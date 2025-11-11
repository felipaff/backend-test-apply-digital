package com.example.hnjava.config.security;

import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.*;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@Component
public class JwtTokenService {

    private final JwtProperties props;

    public JwtTokenService(JwtProperties props) {
        this.props = props;
    }

    public String generate(String subject, Collection<String> roles) {
        Instant now = Instant.now();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .subject(subject)
                .issuer(props.getIssuer())
                .audience(props.getAudience())
                .issueTime(Date.from(now))
                .expirationTime(Date.from(now.plusSeconds(props.getExpirationSeconds())))
                .claim("roles", roles == null ? List.of("ROLE_USER") : roles)
                .build();
        try {
            JWSHeader header = new JWSHeader(JWSAlgorithm.HS256);
            SignedJWT signed = new SignedJWT(header, claims);
            signed.sign(new MACSigner(decodeSecret()));
            return signed.serialize();
        } catch (Exception e) {
            throw new IllegalStateException("Unable to sign JWT", e);
        }
    }

    public JWTClaimsSet validate(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!jwt.verify(new MACVerifier(decodeSecret()))) {
                throw new IllegalArgumentException("Invalid signature");
            }
            JWTClaimsSet claims = jwt.getJWTClaimsSet();
            Instant now = Instant.now();
            if (claims.getExpirationTime() == null || claims.getExpirationTime().toInstant().isBefore(now)) {
                throw new IllegalArgumentException("Token expired");
            }
            if (props.getIssuer() != null && !props.getIssuer().equals(claims.getIssuer())) {
                throw new IllegalArgumentException("Invalid issuer");
            }
            if (props.getAudience() != null && !claims.getAudience().contains(props.getAudience())) {
                throw new IllegalArgumentException("Invalid audience");
            }
            return claims;
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid token", e);
        }
    }

    private byte[] decodeSecret() {
        // La secret debe venir en Base64; si no, usamos bytes directos para no bloquearte en desarrollo
        try {
            return java.util.Base64.getDecoder().decode(props.getSecretBase64());
        } catch (IllegalArgumentException ex) {
            return props.getSecretBase64().getBytes(StandardCharsets.UTF_8);
        }
    }
}
