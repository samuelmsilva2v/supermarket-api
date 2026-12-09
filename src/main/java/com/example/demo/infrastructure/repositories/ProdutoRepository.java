package com.example.demo.infrastructure.repositories;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.domain.models.entities.Produto;

import jakarta.persistence.LockModeType;

public interface ProdutoRepository extends JpaRepository<Produto, UUID>, JpaSpecificationExecutor<Produto> {

	boolean existsByCategoriaId(UUID categoriaId);

	boolean existsByNome(String nome);

	boolean existsByNomeAndIdNot(String nome, UUID id);

	// Trava a linha até o fim da transação, para duas movimentações simultâneas não lerem o mesmo saldo.
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Produto p WHERE p.id = :id")
	Optional<Produto> findByIdParaAtualizacao(@Param("id") UUID id);
}
