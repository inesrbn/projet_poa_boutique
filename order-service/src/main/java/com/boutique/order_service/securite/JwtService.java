package com.boutique.order_service.securite;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey cle;

    public JwtService(@Value("${jwt.secret}") String secret) {
        this.cle = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public Long lireUserId(String jeton) {
        String sujet = Jwts.parser().verifyWith(cle).build()
                .parseSignedClaims(jeton).getPayload().getSubject();
        return Long.valueOf(sujet);
    }
}
