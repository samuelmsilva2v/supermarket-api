package com.example.demo.application.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.dtos.CategoriaRequestDto;
import com.example.demo.application.dtos.CategoriaResponseDto;
import com.example.demo.application.dtos.PaginaResponseDto;
import com.example.demo.domain.services.interfaces.CategoriaDomainService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorias", description = "Cadastro e consulta de categorias de produtos")
@SecurityRequirement(name = "bearer")
public class CategoriaController {

	@Autowired
	private CategoriaDomainService categoriaDomainService;

	@PostMapping
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Cadastra uma categoria")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou nome já cadastrado")
	public CategoriaResponseDto criar(@Valid @RequestBody CategoriaRequestDto request) {
		return categoriaDomainService.registrarCategoria(request);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Atualiza uma categoria")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou nome já usado por outra categoria")
	@ApiResponse(responseCode = "404", description = "Categoria não encontrada")
	public CategoriaResponseDto atualizar(@PathVariable UUID id, @Valid @RequestBody CategoriaRequestDto request) {
		return categoriaDomainService.editarCategoria(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Exclui uma categoria", description = "Só é permitido se nenhum produto estiver associado a ela.")
	@ApiResponse(responseCode = "400", description = "Categoria possui produtos associados")
	@ApiResponse(responseCode = "404", description = "Categoria não encontrada")
	public String excluir(@PathVariable UUID id) {
		return categoriaDomainService.excluirCategoria(id);
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Busca uma categoria pelo ID")
	@ApiResponse(responseCode = "404", description = "Categoria não encontrada")
	public CategoriaResponseDto buscarPorId(@PathVariable UUID id) {
		return categoriaDomainService.consultarCategoriaPorId(id);
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Lista todas as categorias")
	public List<CategoriaResponseDto> listar() {
		return categoriaDomainService.consultarCategorias();
	}

	@GetMapping("/consultar")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Consulta categorias pelo nome", description = "Busca parcial, sem diferenciar maiúsculas. Paginado, com no máximo 100 itens por página.")
	public PaginaResponseDto<CategoriaResponseDto> consultar(@RequestParam(defaultValue = "") String nome,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		return categoriaDomainService.consultarCategoriaPorNome(nome, pagina, tamanho);
	}
}
