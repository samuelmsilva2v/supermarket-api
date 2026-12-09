package com.example.demo.infrastructure.components;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.demo.domain.models.entities.Usuario;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtTokenComponent {

	@Value("${jwt.secret}")
	private String secretKey;

	public String getToken(Usuario usuario) {

		return Jwts.builder().subject(usuario.getUsername())
				.claim("perfil", usuario.getPerfil().getNome())
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + 1800000)) // 30 min
				.signWith(Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8)))
				.compact();
	}
}
