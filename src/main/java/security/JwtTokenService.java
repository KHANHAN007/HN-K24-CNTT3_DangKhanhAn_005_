package security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class JwtTokenService {
    private final SecretKey secretKey;

    public JwtTokenService(String secret) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public JwtUser parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        Object rawRoles = claims.get("roles");
        List<String> roles = rawRoles instanceof List<?> roleList
                ? roleList.stream().map(String::valueOf).toList()
                : List.of();

        return new JwtUser(claims.getSubject(), roles);
    }
}
