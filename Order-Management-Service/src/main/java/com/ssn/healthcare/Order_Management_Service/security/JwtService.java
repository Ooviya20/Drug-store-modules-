
package com.ssn.healthcare.Order_Management_Service.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secret;

    // Generate signing key from Base64 secret
    private SecretKey getSigningKey() {

        byte[] keyBytes = Decoders.BASE64.decode(secret);

        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Extract all claims from JWT
    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Extract employee email from JWT subject
    public String extractEmail(String token) {

        Claims claims = extractAllClaims(token);

        return claims.getSubject();
    }

    // Extract employee role
    public String extractRole(String token) {

        Claims claims = extractAllClaims(token);

        return claims.get("role", String.class);
    }

    // Validate JWT token
    public boolean isTokenValid(String token) {

        try {

            System.out.println("===== JWT SERVICE VALIDATION =====");

            Claims claims = extractAllClaims(token);

            String email = claims.getSubject();
            String role = claims.get("role", String.class);

            System.out.println("EMPLOYEE EMAIL PRESENT: "
                    + (email != null));

            System.out.println("EMPLOYEE ROLE PRESENT: "
                    + (role != null));

            System.out.println("JWT EXPIRATION: "
                    + claims.getExpiration());

            return email != null && !email.isBlank()
                    && role != null && !role.isBlank();

        } catch (Exception e) {

            System.out.println("JWT VALIDATION FAILED: "
                    + e.getClass().getSimpleName());

            return false;
        }
    }
}
