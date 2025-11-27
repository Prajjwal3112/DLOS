package com.dlos.auth_service.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    private final Key key;
    private final long expirationMs;

    public JwtUtil(@Value("${jwt.secret}")String secret,@Value("${jwt.expiration-ms}")long expirationMs){
        byte[] keyBytes=secret.getBytes();
        this.key = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    public String generateToken(String username, Set<String> roles){
        long now =System.currentTimeMillis();
        Date issueDate = new Date(now);
        Date expiry = new Date(now+expirationMs);

        return Jwts.builder()
            .setSubject(username)
                .claim("roles",roles)
        .setIssuedAt(issueDate)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact()
        ;

    }
    public Jws<Claims> validateAndGetClaims(String token) throws JwtException {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
    }

    public String extractUsername(String token) throws  JwtException{
        return validateAndGetClaims(token).getBody().getSubject();

    }

    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) throws JwtException {
        Object raw = validateAndGetClaims(token).getBody().get("roles");
        if (raw instanceof List) {
            return ((List<?>) raw).stream().map(Object::toString).collect(Collectors.toList());
        }
        return List.of();
    }

    public boolean isTokenExpired(String token) {
        try {
            Date exp = validateAndGetClaims(token).getBody().getExpiration();
            return exp.before(new Date());
        } catch (ExpiredJwtException e) {
            return true;
        } catch (JwtException e) {
            // other parse issues => treat as invalid/expired for safety
            return true;
        }
    }
}
