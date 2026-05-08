package com.digipallete.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import java.security.Key;
import java.util.Date;

public class JWTUtil {

    private static final String SECRET_KEY = "YourSuperSecretKeyForJWTTokenGenerationMustBeLongEnough12345";
    private static final long EXPIRATION_TIME = 86400000; // 24 hours
    private static final Key key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

    // -----------------------
    // Generate Token
    // -----------------------
    public static String generateToken(int userId, String email) {
        return Jwts.builder()
                .setSubject(String.valueOf(userId))
                .claim("email", email)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // -----------------------
    // VALIDATE TOKEN (NOW RETURNS BOOLEAN)
    // -----------------------
    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);  // If token is invalid → exception
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // -----------------------
    // Extract Claims
    // -----------------------
    private static Claims getClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    // -----------------------
    // Get User ID
    // -----------------------
    public static int getUserIdFromToken(String token) {
        Claims claims = getClaims(token);
        if (claims != null) {
            return Integer.parseInt(claims.getSubject());
        }
        return -1;
    }

    // -----------------------
    // Get Email
    // -----------------------
    public static String getEmailFromToken(String token) {
        Claims claims = getClaims(token);
        if (claims != null) {
            return claims.get("email", String.class);
        }
        return null;
    }

    // -----------------------
    // Check Expiration
    // -----------------------
    public static boolean isTokenExpired(String token) {
        Claims claims = getClaims(token);
        if (claims != null) {
            return claims.getExpiration().before(new Date());
        }
        return true;
    }

    // -----------------------
    // Expiry Date
    // -----------------------
    public static Date getExpirationDate(String token) {
        Claims claims = getClaims(token);
        if (claims != null) {
            return claims.getExpiration();
        }
        return null;
    }
}
