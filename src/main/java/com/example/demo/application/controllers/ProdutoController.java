package com.example.demo.application.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.dtos.PaginaResponseDto;
import com.example.demo.application.dtos.ProdutoFiltroRequestDto;
import com.example.demo.application.dtos.ProdutoRequestDto;
import com.example.demo.application.dtos.ProdutoResponseDto;
import com.example.demo.domain.services.interfaces.ProdutoDomainService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/produtos")
@Tag(name = "Produtos", description = "Cadastro e consulta de produtos")
@SecurityRequirement(name = "bearer")
public class ProdutoController {

	@Autowired
	private ProdutoDomainService produtoDomainService;

	@PostMapping
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Cadastra um produto", description = "A quantidade informada é o estoque inicial.")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou nome já cadastrado")
	@ApiResponse(responseCode = "404", description = "Categoria não encontrada")
	public ProdutoResponseDto criar(@Valid @RequestBody ProdutoRequestDto request) {
		return produtoDomainService.registrarProduto(request);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Atualiza um produto", description = "A quantidade enviada é ignorada: o estoque só muda por movimentação.")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou nome já cadastrado")
	@ApiResponse(responseCode = "404", description = "Produto ou categoria não encontrado")
	public ProdutoResponseDto atualizar(@PathVariable UUID id, @Valid @RequestBody ProdutoRequestDto request) {
		return produtoDomainService.atualizarProduto(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Exclui um produto", description = "Só é permitido com o estoque zerado.")
	@ApiResponse(responseCode = "400", description = "Produto ainda possui estoque")
	@ApiResponse(responseCode = "404", description = "Produto não encontrado")
	public String excluir(@PathVariable UUID id) {
		return produtoDomainService.excluirProduto(id);
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Busca um produto pelo ID")
	@ApiResponse(responseCode = "404", description = "Produto não encontrado")
	public ProdutoResponseDto buscarPorId(@PathVariable UUID id) {
		return produtoDomainService.consultarProdutoPorId(id);
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Lista todos os produtos")
	public List<ProdutoResponseDto> listar() {
		return produtoDomainService.consultarProdutos();
	}

	@GetMapping("/consultar")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Consulta produtos por filtros", description = "Filtra por nome, faixa de preço, faixa de quantidade, unidade de medida e categoria. Paginado, com no máximo 100 itens por página.")
	public PaginaResponseDto<ProdutoResponseDto> consultar(@ModelAttribute ProdutoFiltroRequestDto filtro,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		return produtoDomainService.consultarProdutosPaginado(filtro, pagina, tamanho);
	}
}
