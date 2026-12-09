package com.example.demo.domain.exceptions;

public abstract class DomainException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	protected DomainException(String mensagem) {
		super(mensagem);
	}
}
