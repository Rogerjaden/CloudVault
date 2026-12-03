package com.cloudvault.security;

import com.cloudvault.user.enums.Role;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class JWTService {

  private final SecretKey signingKey;
  private final long expirationTime;

  public JWTService(
      @Value("${jwt.secret}") String secretKey,
      @Value("${jwt.accessExpirationMs}") long expirationTime) {
    if (expirationTime <= 0) {
      throw new IllegalArgumentException("JWT expiration must be greater than zero");
    }

    byte[] keyBytes = Decoders.BASE64.decode(secretKey);
    this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    this.expirationTime = expirationTime;
  }

  public String generateToken(String username, Role role) {
    Instant issuedAt = Instant.now();
    Map<String, Object> claims = new HashMap<>();
    claims.put("role", role.name());

    return Jwts.builder()
        .claims(claims)
        .subject(username)
        .issuedAt(Date.from(issuedAt))
        .expiration(Date.from(issuedAt.plusMillis(expirationTime)))
        .signWith(signingKey, Jwts.SIG.HS256)
        .compact();
  }

  public String extractUserName(String token) {
    return extractClaim(token, Claims::getSubject);
  }

  public String extractRole(String token) {
    return extractClaim(token, claims -> claims.get("role", String.class));
  }

  public <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
    return claimResolver.apply(extractAllClaims(token));
  }

  public boolean validateToken(String token, UserDetails userDetails) {
    Claims claims = extractAllClaims(token);
    String username = claims.getSubject();
    String role = claims.get("role", String.class);
    Date issuedAt = claims.getIssuedAt();
    Date expiration = claims.getExpiration();
    Date now = new Date();

    if (username == null
        || username.isBlank()
        || role == null
        || issuedAt == null
        || expiration == null) {
      return false;
    }

    Role.valueOf(role);

    return username.equals(userDetails.getUsername())
        && !issuedAt.after(now)
        && expiration.after(now)
        && expiration.after(issuedAt);
  }

  public long getAccessTokenExpirationMs() {
    return expirationTime;
  }

  private Claims extractAllClaims(String token) {
    return Jwts.parser().verifyWith(signingKey).build().parseSignedClaims(token).getPayload();
  }
}
