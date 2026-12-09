package com.example.demo.domain.exceptions;

public class UltimoAdministradorException extends DomainException {

	private static final long serialVersionUID = 1L;

	public UltimoAdministradorException() {
		super("Não é possível inativar ou rebaixar o último administrador ativo do sistema.");
	}
}
