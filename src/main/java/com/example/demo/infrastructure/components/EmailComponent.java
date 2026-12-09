package com.example.demo.infrastructure.components;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EmailComponent {

	@Autowired
	private JavaMailSender mailSender;

	@Value("${app.mail.remetente}")
	private String remetente;

	public void enviarCodigoRedefinicao(String destinatario, String nome, String codigo) {

		var mensagem = new SimpleMailMessage();
		mensagem.setFrom(remetente);
		mensagem.setTo(destinatario);
		mensagem.setSubject("Código para redefinir sua senha - Supermercado");
		mensagem.setText("""
				Olá, %s!

				Recebemos uma solicitação de redefinição de senha para a sua conta no sistema Supermercado.

				Seu código de redefinição é: %s

				Informe esse código na tela "Esqueci minha senha" para cadastrar uma nova senha.
				Ele vale por 15 minutos e só pode ser usado uma vez.

				Se você não solicitou essa alteração, ignore este e-mail: sua senha atual continua valendo.
				""".formatted(nome, codigo));

		mailSender.send(mensagem);
	}
}
