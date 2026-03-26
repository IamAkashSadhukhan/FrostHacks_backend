package com.akash.ai_classroom.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;


import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.UserRepository;

import javax.crypto.SecretKey;

@Component
public class JwtUtil {
	@Autowired
	private UserRepository userRepository;

    private final String SECRET = "mysecretkeymysecretkeymysecretkey";

    

    private SecretKey getSignKey() {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }

    public String generateToken(String email) {
    	 User user = userRepository.findByEmail(email).orElseThrow();


        return Jwts.builder()
                .subject(email)
                .claim("role", user.getRole().name())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))
                .signWith(getSignKey())
                .compact();
    }
    
    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                .verifyWith(getSignKey())
                .build()
                .parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}