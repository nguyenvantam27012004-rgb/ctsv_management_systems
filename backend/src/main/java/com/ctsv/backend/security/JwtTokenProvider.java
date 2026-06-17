package com.ctsv.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;

import static org.aspectj.bridge.Version.getTime;

@Component
public class JwtTokenProvider {
    private final String JWT_SECRET ="SecretKeyNhomLVSTUGraduationProjectWebManagementSystem2026";
    private final long JWT_Expiration=86400000L;// 1 ngay
    private final Key key = Keys.hmacShaKeyFor(JWT_SECRET.getBytes());
    public String generateToken(String username, String roleName ){
        Date now = new Date();
        Date expiryDate=new Date(now.getTime()+JWT_Expiration);
        return Jwts.builder()
                .setSubject(username)
                .claim("role", roleName)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    public String getRoleFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.get("role", String.class);
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            
        }
        return false;
    }
}
