package com.personalfinance.prp.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import java.nio.charset.StandardCharsets;

public class JwtTokenGenerator {

    public static void main(String[] args) {
        String secret = "SecretKey@123forInvestmentPlatformJWT";

        String jwt = Jwts.builder()
                .claim("userId", "users/12345") // example userId
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();

        System.out.println("Generated JWT token:");
        System.out.println(jwt);
    }
}
