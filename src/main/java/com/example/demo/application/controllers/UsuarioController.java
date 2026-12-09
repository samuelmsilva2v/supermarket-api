package com.example.demo.application.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.application.dtos.AlterarSenhaRequestDto;
import com.example.demo.application.dtos.AtualizarStatusUsuarioRequestDto;
import com.example.demo.application.dtos.AutenticarUsuarioRequestDto;
import com.example.demo.application.dtos.AutenticarUsuarioResponseDto;
import com.example.demo.application.dtos.CriarUsuarioRequestDto;
import com.example.demo.application.dtos.CriarUsuarioResponseDto;
import com.example.demo.application.dtos.EditarPerfilPropioRequestDto;
import com.example.demo.application.dtos.EditarUsuarioRequestDto;
import com.example.demo.application.dtos.EsqueciSenhaRequestDto;
import com.example.demo.application.dtos.PaginaResponseDto;
import com.example.demo.application.dtos.RedefinirSenhaRequestDto;
import com.example.demo.application.dtos.UsuarioFiltroRequestDto;
import com.example.demo.application.dtos.UsuarioResponseDto;
import com.example.demo.domain.services.interfaces.UsuarioDomainService;

import io.jsonwebtoken.Claims;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuario")
@Tag(name = "Usuários", description = "Autenticação, recuperação de senha e gestão de usuários")
public class UsuarioController {

	@Autowired
	private UsuarioDomainService usuarioDomainService;

	@PostMapping("criar")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Cadastra um usuário", description = "Restrito a administradores, que podem criar tanto operadores quanto outros administradores.")
	@ApiResponse(responseCode = "400", description = "Dados inválidos, e-mail ou username já cadastrado")
	@ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
	public CriarUsuarioResponseDto criar(@Valid @RequestBody CriarUsuarioRequestDto request) {
		return usuarioDomainService.criarUsuario(request);
	}

	@PostMapping("autenticar")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Autentica um usuário", description = "Login pelo username. Devolve um token JWT válido por 30 minutos.")
	@ApiResponse(responseCode = "400", description = "Credenciais inválidas ou usuário inativo")
	public AutenticarUsuarioResponseDto autenticar(@Valid @RequestBody AutenticarUsuarioRequestDto request) {
		return usuarioDomainService.autenticarUsuario(request);
	}

	@PostMapping("esqueci-senha")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Solicita um código de redefinição de senha", description = "Envia por e-mail um código de uso único, válido por 15 minutos. A senha atual continua valendo até o código ser usado.")
	@ApiResponse(responseCode = "404", description = "Nenhum usuário com o e-mail informado")
	public void esqueciSenha(@Valid @RequestBody EsqueciSenhaRequestDto request) {
		usuarioDomainService.esqueciSenha(request);
	}

	@PostMapping("redefinir-senha")
	@ResponseStatus(HttpStatus.OK)
	@Operation(summary = "Redefine a senha com o código recebido por e-mail", description = "O código deixa de valer depois de usado.")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou código inválido/expirado")
	public void redefinirSenha(@Valid @RequestBody RedefinirSenhaRequestDto request) {
		usuarioDomainService.redefinirSenha(request);
	}

	@GetMapping
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Consulta usuários por filtros", description = "Restrito a administradores. Filtra por username, nome, status e perfil. Paginado, com no máximo 100 itens por página.")
	@ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
	public PaginaResponseDto<UsuarioResponseDto> consultar(@ModelAttribute UsuarioFiltroRequestDto filtro,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "10") int tamanho) {
		return usuarioDomainService.consultarUsuariosPaginado(filtro, pagina, tamanho);
	}

	@GetMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Busca um usuário pelo ID", description = "Restrito a administradores.")
	@ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado")
	public UsuarioResponseDto buscarPorId(@PathVariable UUID id) {
		return usuarioDomainService.consultarUsuarioPorId(id);
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Edita um usuário", description = "Restrito a administradores. Não permite rebaixar o último administrador ativo.")
	@ApiResponse(responseCode = "400", description = "Dados inválidos, e-mail ou username já cadastrado, ou último administrador")
	@ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado")
	public UsuarioResponseDto editar(@PathVariable UUID id, @Valid @RequestBody EditarUsuarioRequestDto request) {
		return usuarioDomainService.editarUsuario(id, request);
	}

	@PatchMapping("/{id}/status")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Ativa ou inativa um usuário", description = "Restrito a administradores. Não permite inativar o último administrador ativo. A inativação vale na hora, mesmo para tokens já emitidos.")
	@ApiResponse(responseCode = "400", description = "Último administrador ativo")
	@ApiResponse(responseCode = "403", description = "Acesso restrito a administradores")
	@ApiResponse(responseCode = "404", description = "Usuário não encontrado")
	public UsuarioResponseDto atualizarStatus(@PathVariable UUID id,
			@Valid @RequestBody AtualizarStatusUsuarioRequestDto request) {
		return usuarioDomainService.atualizarStatusUsuario(id, request);
	}

	@GetMapping("/me")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Consulta os dados do usuário autenticado")
	public UsuarioResponseDto consultarPerfilProprio(HttpServletRequest httpRequest) {
		var claims = (Claims) httpRequest.getAttribute("claims");
		return usuarioDomainService.consultarPerfilProprio(claims.getSubject());
	}

	@PutMapping("/me")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Edita nome, sobrenome e e-mail do usuário autenticado")
	@ApiResponse(responseCode = "400", description = "Dados inválidos ou e-mail já cadastrado")
	public UsuarioResponseDto editarPerfilProprio(@Valid @RequestBody EditarPerfilPropioRequestDto request,
			HttpServletRequest httpRequest) {
		var claims = (Claims) httpRequest.getAttribute("claims");
		return usuarioDomainService.editarPerfilProprio(claims.getSubject(), request);
	}

	@PutMapping("/me/senha")
	@ResponseStatus(HttpStatus.OK)
	@SecurityRequirement(name = "bearer")
	@Operation(summary = "Troca a senha do usuário autenticado")
	@ApiResponse(responseCode = "400", description = "Senha atual incorreta ou nova senha fora do padrão")
	public UsuarioResponseDto alterarSenha(@Valid @RequestBody AlterarSenhaRequestDto request,
			HttpServletRequest httpRequest) {
		var claims = (Claims) httpRequest.getAttribute("claims");
		return usuarioDomainService.alterarSenha(claims.getSubject(), request);
	}
}
