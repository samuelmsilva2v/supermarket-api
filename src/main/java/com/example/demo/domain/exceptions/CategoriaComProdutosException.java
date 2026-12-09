package com.example.demo.domain.exceptions;

public class CategoriaComProdutosException extends DomainException {

	private static final long serialVersionUID = 1L;

	public CategoriaComProdutosException(String nome) {
		super("Não é possível excluir a categoria \"" + nome + "\" pois existem produtos associados a ela.");
	}
}
