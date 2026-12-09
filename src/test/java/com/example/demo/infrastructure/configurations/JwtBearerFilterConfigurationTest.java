package com.example.demo.infrastructure.configurations;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.example.demo.infrastructure.filters.JwtBearerFilter;
import com.example.demo.infrastructure.repositories.UsuarioRepository;

class JwtBearerFilterConfigurationTest {

	@Test
	void jwtFilter_deveRegistrarFiltroParaTodasRotasDaApi() {

		var configuration = new JwtBearerFilterConfiguration();
		ReflectionTestUtils.setField(configuration, "jwtSecret", "468041be-f345-4188-8136-4bdeef74b376");

		var registration = configuration.jwtFilter(mock(UsuarioRepository.class));

		assertInstanceOf(JwtBearerFilter.class, registration.getFilter());
		assertTrue(registration.getUrlPatterns().contains("/api/*"));
	}
}
