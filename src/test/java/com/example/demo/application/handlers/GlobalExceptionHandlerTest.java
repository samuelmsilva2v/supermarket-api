package com.example.demo.application.handlers;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.domain.exceptions.CategoriaComProdutosException;
import com.example.demo.domain.exceptions.EstoqueInsuficienteException;

import jakarta.persistence.EntityNotFoundException;

class GlobalExceptionHandlerTest {

	private GlobalExceptionHandler handler;

	@BeforeEach
	void setUp() {
		handler = new GlobalExceptionHandler();
	}

	@Test
	void handleDomainException_deveRetornarBadRequestComMensagem() {

		var response = handler.handleDomainException(new EstoqueInsuficienteException("Arroz", 5, 10));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Estoque insuficiente para o produto 'Arroz': disponível 5, solicitado 10.", response.getBody());
	}

	@Test
	void handleDomainException_deveTratarCategoriaComProdutos() {

		var response = handler.handleDomainException(new CategoriaComProdutosException("Bebidas"));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Não é possível excluir a categoria \"Bebidas\" pois existem produtos associados a ela.",
				response.getBody());
	}

	@Test
	void handleEntityNotFoundException_deveRetornarNotFound() {

		var response = handler.handleEntityNotFoundException(new EntityNotFoundException("não encontrado"));

		assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
		assertEquals("não encontrado", response.getBody());
	}

	@Test
	void handleIllegalArgumentException_deveRetornarBadRequest() {

		var response = handler.handleIllegalArgumentException(new IllegalArgumentException("argumento inválido"));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("argumento inválido", response.getBody());
	}

	@Test
	void handleRequisicaoMalFormada_deveRetornarBadRequestSemDetalhesInternos() {

		var response = handler.handleRequisicaoMalFormada(new RuntimeException("JSON parse error: ..."));

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertEquals("Requisição inválida.", response.getBody());
	}

	@Test
	void handleGenericException_deveManterStatusDeExcecoesDoSpring() {

		var response = handler.handleGenericException(new ResponseStatusException(HttpStatus.CONFLICT, "conflito"));

		assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
		assertEquals("conflito", response.getBody());
	}

	@Test
	void handleGenericException_deveRetornar500SemExporMensagemInterna() {

		var response = handler.handleGenericException(new NullPointerException("Cannot invoke \"x\" because null"));

		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertEquals("Ocorreu um erro inesperado.", response.getBody());
	}
}
