package com.example.demo.infrastructure.configurations;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.demo.infrastructure.filters.JwtBearerFilter;
import com.example.demo.infrastructure.repositories.UsuarioRepository;

@Configuration
public class JwtBearerFilterConfiguration {

	@Value("${jwt.secret}")
	private String jwtSecret;

	@Bean
	FilterRegistrationBean<JwtBearerFilter> jwtFilter(UsuarioRepository usuarioRepository) {

		FilterRegistrationBean<JwtBearerFilter> filter = new FilterRegistrationBean<JwtBearerFilter>();
		filter.setFilter(new JwtBearerFilter(jwtSecret, usuarioRepository));
		filter.addUrlPatterns("/api/*");

		return filter;
	}

}
