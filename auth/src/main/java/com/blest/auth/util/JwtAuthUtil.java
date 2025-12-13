package com.blest.auth.util;

import java.time.Duration;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtAuthUtil {
    private final SecretKey signingKey;
    private final long ttlMs;
    private final JwtParser jwtParser;

    public JwtAuthUtil(
        @Value("${jwt.secret-key}") String secretKey,
        @Value("${jwt.ttl}") Duration ttl
    ) {
        signingKey = Keys.hmacShaKeyFor(secretKey.getBytes());
        jwtParser = Jwts.parser().verifyWith(signingKey).build();
        ttlMs = ttl.toMillis();
    }

    public Authentication getAuthentication(String token) throws JwtException, IllegalArgumentException {
        final Claims claims = jwtParser.parseSignedClaims(token).getPayload();
        final String username = claims.getSubject();
        final List<?> roles = claims.get("roles", List.class);
        System.out.println(username + "<--- username");
        System.out.println(roles.toString());
        final List<SimpleGrantedAuthority> authorities = roles == null 
                ? List.of()
                : roles.stream().map(Object::toString).map(SimpleGrantedAuthority::new).toList();
        return new UsernamePasswordAuthenticationToken(username, null, authorities);
    }

    public String generateToken(String username, List<String> roles) {
        final long currentTimeMillis = System.currentTimeMillis();
        return Jwts
                .builder()
                .subject(username)
                .claim("roles", roles)
                .issuedAt(new Date(currentTimeMillis))
                .expiration(new Date(currentTimeMillis + ttlMs))
                .signWith(signingKey)
                .compact();
    }
}
