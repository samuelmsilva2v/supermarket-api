package com.example.demo.domain.exceptions;

public class CodigoRedefinicaoInvalidoException extends DomainException {

	private static final long serialVersionUID = 1L;

	public CodigoRedefinicaoInvalidoException() {
		super("Código de redefinição inválido ou expirado. Solicite um novo código.");
	}
}
