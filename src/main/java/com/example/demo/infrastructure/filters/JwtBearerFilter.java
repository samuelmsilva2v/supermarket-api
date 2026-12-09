package com.example.demo.infrastructure.filters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import org.springframework.web.filter.GenericFilterBean;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class JwtBearerFilter extends GenericFilterBean {

	private final SecretKey chave;

	public JwtBearerFilter(String secretKey) {
		this.chave = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
	}

	@Override
	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
			throws IOException, ServletException {

		final HttpServletRequest request = (HttpServletRequest) servletRequest;
		final HttpServletResponse response = (HttpServletResponse) servletResponse;

		if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
			response.setStatus(HttpServletResponse.SC_OK);
			filterChain.doFilter(request, response);
			return;
		}

		// getRequestURI() vem cru (com ";..." e "%xx"), enquanto o Spring roteia pelo caminho decodificado;
		// comparar o cru deixaria "/api/usuario;x" escapar da checagem de administrador.
		String uri = request.getServletPath() + (request.getPathInfo() != null ? request.getPathInfo() : "");
		if (uri.equals("/api/usuario/autenticar") || uri.equals("/api/usuario/esqueci-senha")) {
			filterChain.doFilter(request, response);
			return;
		}

		final String authHeader = request.getHeader("Authorization");
		if (authHeader == null || !authHeader.startsWith("Bearer ")) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Acesso não autorizado.");

			return;
		}

		try {
			final String token = authHeader.substring(7);
			Claims claims = Jwts.parser().verifyWith(chave).build().parseSignedClaims(token).getPayload();

			boolean autoatendimento = uri.equals("/api/usuario/me") || uri.equals("/api/usuario/me/senha");
			boolean restritoAAdministrador = !autoatendimento
					&& (uri.equals("/api/usuario") || uri.matches("/api/usuario/.+"));
			if (restritoAAdministrador && !"Administrador".equals(claims.get("perfil", String.class))) {
				response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acesso restrito a administradores.");
				return;
			}

			request.setAttribute("claims", claims);
			filterChain.doFilter(request, response);
		}
		catch (Exception e) {
			response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Token inválido ou expirado.");
		}
	}
}
