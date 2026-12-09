package com.example.demo.application.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.dtos.DashboardResponseDto;
import com.example.demo.domain.services.interfaces.CategoriaDomainService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Indicadores do estoque")
@SecurityRequirement(name = "bearer")
public class DashboardController {

	@Autowired
	private CategoriaDomainService categoriaDomainService;

	@GetMapping("produtos-categoria")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Conta os produtos com estoque por categoria", description = "Categorias sem produtos em estoque aparecem com zero.")
	public List<DashboardResponseDto> produtosPorCategoria() {
		return categoriaDomainService.buscarQuantidadePorCategoria();
	}
}
