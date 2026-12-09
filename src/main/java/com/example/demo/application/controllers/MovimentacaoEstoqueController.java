package com.example.demo.application.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.dtos.MovimentacaoEstoqueResponseDto;
import com.example.demo.application.dtos.PaginaResponseDto;
import com.example.demo.application.dtos.RegistrarMovimentacaoEstoqueRequestDto;
import com.example.demo.domain.services.interfaces.MovimentacaoEstoqueDomainService;

import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/movimentacoes-estoque")
@Tag(name = "Movimentações de estoque", description = "Entradas e saídas de estoque dos produtos")
@SecurityRequirement(name = "bearer")
public class MovimentacaoEstoqueController {

	@Autowired
	private MovimentacaoEstoqueDomainService movimentacaoEstoqueDomainService;

	@PostMapping
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Registra uma entrada ou saída de estoque", description = "Atualiza a quantidade do produto e guarda a movimentação no histórico, em nome do usuário autenticado. Uma saída não pode deixar o estoque negativo.")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou estoque insuficiente")
	@ApiResponse(responseCode = "404", description = "Produto não encontrado")
	public MovimentacaoEstoqueResponseDto registrar(@Valid @RequestBody RegistrarMovimentacaoEstoqueRequestDto request,
			HttpServletRequest httpRequest) {
		var claims = (Claims) httpRequest.getAttribute("claims");
		return movimentacaoEstoqueDomainService.registrarMovimentacao(request, claims.getSubject());
	}

	@GetMapping("/produto/{produtoId}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Consulta o histórico de movimentações de um produto", description = "Da mais recente para a mais antiga. Paginado, com no máximo 100 itens por página.")
	@ApiResponse(responseCode = "404", description = "Produto não encontrado")
	public PaginaResponseDto<MovimentacaoEstoqueResponseDto> consultarHistorico(@PathVariable UUID produtoId,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		return movimentacaoEstoqueDomainService.consultarHistoricoPorProduto(produtoId, pagina, tamanho);
	}
}
