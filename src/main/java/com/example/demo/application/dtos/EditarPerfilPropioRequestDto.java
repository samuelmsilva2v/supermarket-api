package com.example.demo.application.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EditarPerfilPropioRequestDto {

	@Size(min = 2, max = 50, message = "O nome deve ter entre 2 e 50 caracteres.")
	@NotEmpty(message = "Por favor, informe o nome do usuário.")
	private String nome;

	@Size(min = 2, max = 50, message = "O sobrenome deve ter entre 2 e 50 caracteres.")
	@NotEmpty(message = "Por favor, informe o sobrenome do usuário.")
	private String sobrenome;

	@Size(max = 50, message = "O e-mail deve ter no máximo 50 caracteres.")
	@Email(message = "Por favor, informe um endereço de e-mail válido.")
	@NotEmpty(message = "Por favor, informe o e-mail do usuário.")
	private String email;
}
