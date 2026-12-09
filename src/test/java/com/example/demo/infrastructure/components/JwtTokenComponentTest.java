package com.example.demo.infrastructure.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.domain.models.entities.Perfil;
import com.example.demo.domain.models.entities.Usuario;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

class JwtTokenComponentTest {

	private static final String SECRET_KEY = "468041be-f345-4188-8136-4bdeef74b376";

	private final JwtTokenComponent jwtTokenComponent = new JwtTokenComponent();

	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(jwtTokenComponent, "secretKey", SECRET_KEY);
	}

	@Test
	void getToken_deveGerarTokenValidoComSubjectEPerfil() {

		var perfil = new Perfil();
		perfil.setId(UUID.randomUUID());
		perfil.setNome("Administrador");

		var usuario = new Usuario();
		usuario.setId(UUID.randomUUID());
		usuario.setUsername("joao.silva");
		usuario.setPerfil(perfil);

		var token = jwtTokenComponent.getToken(usuario);

		assertNotNull(token);
		assertTrue(token.split("\\.").length == 3);

		Claims claims = Jwts.parser().verifyWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8)))
				.build().parseSignedClaims(token).getPayload();

		assertEquals("joao.silva", claims.getSubject());
		assertEquals("Administrador", claims.get("perfil", String.class));
		assertTrue(claims.getExpiration().after(claims.getIssuedAt()));
	}
}
