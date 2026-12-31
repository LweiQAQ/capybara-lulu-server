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

/**
 * JWT 只承载用户 ID 作为主体。
 * 所属组与组内角色每次请求由 SessionService 实时从数据库解析，
 * 这样"移除成员 / 解散组 / 通过审核"能立即生效，无需等令牌过期。
 */
@Component
@RequiredArgsConstructor
public class JwtUtil {

  private final JwtProperties properties;

  private Key key() {
    return Keys.hmacShaKeyFor(properties.getSecret().getBytes(StandardCharsets.UTF_8));
  }

  public String issue(String userId) {
    long now = System.currentTimeMillis();
    return Jwts.builder()
        .setSubject(userId)
        .setIssuedAt(new Date(now))
        .setExpiration(new Date(now + properties.getTtlSeconds() * 1000L))
        .signWith(key(), SignatureAlgorithm.HS256)
        .compact();
  }

  /** 解析失败或过期返回 null。 */
  public String parse(String token) {
    if (token == null || token.isEmpty()) {
      return null;
    }
    try {
      Claims claims = Jwts.parserBuilder()
          .setSigningKey(key())
          .build()
          .parseClaimsJws(token)
          .getBody();
      return claims.getSubject();
    } catch (JwtException | IllegalArgumentException e) {
      return null;
    }
  }
}