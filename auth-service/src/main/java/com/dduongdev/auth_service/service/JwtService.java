package com.dduongdev.auth_service.service;

import java.security.Key;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${jwt.secret}")
	private String secretKey;

	@Value("${jwt.expiration.ms}")
	private long jwtExpiration;

	/**
	 * Phương thức chính để tạo token. Nó nhận vào các claims bổ sung (ví dụ: roles)
	 * và subject (sẽ là userId).
	 * 
	 * @param extraClaims Các thông tin thêm muốn đưa vào payload.
	 * @param subject     Thông tin chính của token, chúng ta sẽ dùng userId.
	 * @return Chuỗi JWT đã được ký.
	 */
	public String generateToken(Map<String, Object> extraClaims, String subject) {
		return Jwts.builder().setHeaderParam("typ", "JWT") // (Best practice) Thêm header type
				.setClaims(extraClaims).setSubject(subject).setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + jwtExpiration))
				.signWith(getSignInKey(), SignatureAlgorithm.HS256).compact();
	}

	/**
	 * Trích xuất subject từ token (sẽ là userId).
	 * 
	 * @param token Chuỗi JWT.
	 * @return Subject của token.
	 */
	public String extractSubject(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	/**
	 * Phương thức chung để trích xuất một claim bất kỳ từ token.
	 */
	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSignInKey()).build().parseClaimsJws(token).getBody();
	}

	private Key getSignInKey() {
		byte[] keyBytes = secretKey.getBytes();
		return Keys.hmacShaKeyFor(keyBytes);
	}
}