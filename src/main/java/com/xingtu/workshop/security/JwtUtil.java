package com.xingtu.workshop.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expire-days}")
    private int expireDays;

    public String generateToken(Integer workerId, String workNo, String name, boolean isAdmin) {
        Instant now = Instant.now();
        return JWT.create()
                .withClaim("workerId", workerId)
                .withClaim("workNo", workNo)
                .withClaim("name", name)
                .withClaim("isAdmin", isAdmin)
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plus(expireDays, ChronoUnit.DAYS)))
                .sign(Algorithm.HMAC256(secret));
    }

    public DecodedJWT verify(String token) {
        return JWT.require(Algorithm.HMAC256(secret)).build().verify(token);
    }

    public Integer getWorkerId(String token) {
        return verify(token).getClaim("workerId").asInt();
    }

    public boolean isAdmin(String token) {
        Boolean v = verify(token).getClaim("isAdmin").asBoolean();
        return Boolean.TRUE.equals(v);
    }
}
