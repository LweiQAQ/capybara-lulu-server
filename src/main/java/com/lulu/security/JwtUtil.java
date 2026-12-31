package com.lulu.security;

import com.lulu.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtUtil {

  private final JwtProperties properties;

  private Key key() {
    return Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
  }

  public String issue(CurrentUser user) {
    long now = System.currentTimeMillis();
    return Jwts.builder()
        .setSubject(user.getId())
        .claim("nickname", user.getNickname())
        .claim("role", user.getRole())
        .setIssuedAt(new Date(now))
        .setExpiration(new Date(now + properties.getTtlSeconds() * 1000L))
        .signWith(key(), SignatureAlgorithm.HS256)
        .compact();
  }

  /** 解析失败或过期返回 null。 */
  public CurrentUser parse(String token) {
    if (token == null || token.isEmpty()) {
      return null;
    }
    try {
      Claims claims = Jwts.parserBuilder()
          .setSigningKey(key())
          .build()
          .parseClaimsJws(token)
          .getBody();
      String role = claims.get("role", String.class);
      String nickname = claims.get("nickname", String.class);
      return new CurrentUser(claims.getSubject(), nickname == null ? "" : nickname,
          role == null ? "user" : role);
    } catch (JwtException | IllegalArgumentException e) {
      return null;
    }
  }
}