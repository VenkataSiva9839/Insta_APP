package insta_app.jwt;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.lang.Maps;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	@Value("${myapp.jwt.secret}")
	private String secret;

	@Value("${myapp.jwt.access.expiration}")
	private long accessExpiry;

	@Value("${myapp.jwt.refresh.expiration}")
	private long refreshExpiry;
	
	private Key getSignatureKey() {
	    return Keys.hmacShaKeyFor(secret.getBytes());
	}

	private String generateToken(String username, long expiration, String role)
	{
		System.out.println("JWT Service");
		System.out.println(role);
		System.out.println(username);
		System.out.println(expiration);
		return Jwts.builder().setClaims(Maps.of("role", role).build())
				.setSubject(username)
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getSignatureKey(), SignatureAlgorithm.HS256).compact();

	}
	
	public String accessToken(String username, String role) {
		return generateToken(username, accessExpiry, role);
	}

	public String refreshToken(String username, String role) {
		return generateToken(username, refreshExpiry, role);
	}

	public String getUsername(String token) {
		
		return parseJwtClaims(token).getSubject();
	}

	public String getRole(String token) {
		return parseJwtClaims(token).get("role", String.class);
	}

	private Claims parseJwtClaims(String token) {
		return Jwts.parserBuilder().setSigningKey(getSignatureKey()).build().parseClaimsJws(token).getBody();
	}



}
