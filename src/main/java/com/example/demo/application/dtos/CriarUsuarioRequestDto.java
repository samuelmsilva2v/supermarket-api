package com.example.demo.application.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CriarUsuarioRequestDto {

	@Size(min = 2, max = 50, message = "O nome deve ter entre 2 e 50 caracteres.")
	@NotEmpty(message = "Por favor, informe o nome do usuário.")
	private String nome;

	@Size(min = 2, max = 50, message = "O sobrenome deve ter entre 2 e 50 caracteres.")
	@NotEmpty(message = "Por favor, informe o sobrenome do usuário.")
	private String sobrenome;

	@Size(min = 3, max = 50, message = "O username deve ter entre 3 e 50 caracteres.")
	@NotEmpty(message = "Por favor, informe o username do usuário.")
	private String username;

	@Size(max = 50, message = "O e-mail deve ter no máximo 50 caracteres.")
	@Email(message = "Por favor, informe um endereço de e-mail válido.")
	@NotEmpty(message = "Por favor, informe o e-mail do usuário.")
	private String email;

	@Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!])(?!.*\\s).{8,}$", message = "Informe a senha com letras minúsculas, maiúsculas, números, símbolos e pelo menos 8 caracteres.")
	@NotEmpty(message = "Por favor, informe a senha do usuário.")
	private String senha;

	@Pattern(regexp = "^(Administrador|Operador)$", message = "O perfil deve ser Administrador ou Operador.")
	@NotEmpty(message = "Por favor, informe o perfil do usuário.")
	private String perfil;
}
