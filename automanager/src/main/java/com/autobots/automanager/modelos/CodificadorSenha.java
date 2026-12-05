package com.autobots.automanager.modelos;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.autobots.automanager.entitades.Credencial;
import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Usuario;

// Senhas nunca são gravadas em texto puro: passam pelo BCrypt antes de ir para o banco.
@Component
public class CodificadorSenha {
	@Autowired
	private PasswordEncoder codificador;

	public void codificar(Credencial credencial) {
		if (credencial instanceof CredencialUsuarioSenha) {
			CredencialUsuarioSenha usuarioSenha = (CredencialUsuarioSenha) credencial;
			if (usuarioSenha.getSenha() != null && !usuarioSenha.getSenha().isBlank()) {
				usuarioSenha.setSenha(codificador.encode(usuarioSenha.getSenha()));
			}
		}
	}

	// credenciais enviadas dentro do cadastro de um usuário
	public void codificar(Usuario usuario) {
		for (Credencial credencial : usuario.getCredenciais()) {
			if (credencial.getCriacao() == null) {
				credencial.setCriacao(new Date());
			}
			codificar(credencial);
		}
	}
}
