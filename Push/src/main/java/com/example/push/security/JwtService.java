package com.example.push.security;

import com.example.push.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

	private final JwtProperties jwtProperties;

	public JwtService(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
	}

	private Key getSigningKey() {
		// HS256 key must be at least 256 bits for JJWT; secret should be "strong enough" in real deployments.
		return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
	}

	public String generateToken(Long userId, String username, String role) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + jwtProperties.getTtlSeconds() * 1000);

		return Jwts.builder()
			.setSubject(username)
			.setIssuedAt(now)
			.setExpiration(exp)
			.claim("uid", userId)
			.claim("role", role)
			.signWith(getSigningKey(), SignatureAlgorithm.HS256)
			.compact();
	}

	public Claims parseClaims(String token) {
		// JJWT 0.12.x: Jwts.parser() -> JwtParserBuilder, 需要先 build() 才能 parseClaimsJws()
		return Jwts.parser()
			.setSigningKey(getSigningKey())
			.build()
			.parseClaimsJws(token)
			.getBody();
	}
}

