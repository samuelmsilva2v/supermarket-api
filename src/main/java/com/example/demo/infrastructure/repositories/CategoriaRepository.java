package com.example.demo.infrastructure.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.application.dtos.DashboardResponseDto;
import com.example.demo.domain.models.entities.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, UUID> {

	Categoria findByNome(String nome);

	boolean existsByNome(String nome);

	boolean existsByNomeAndIdNot(String nome, UUID id);

	Page<Categoria> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

	// Conta produtos com estoque, em vez de somar quantidades: somar kg com unidades e litros não tem significado.
	@Query(value = """
	        SELECT
	            c.nome as nomeCategoria,
	            COUNT(CASE WHEN p.quantidade > 0 THEN 1 END) as qtdProdutos
	        FROM categoria c
	        LEFT JOIN produto p ON p.categoria_id = c.id
	        GROUP BY c.nome
	    """, nativeQuery = true)
	List<DashboardResponseDto> searchQuantityByCategory();
}
