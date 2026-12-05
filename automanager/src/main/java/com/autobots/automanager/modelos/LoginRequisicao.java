package com.autobots.automanager.modelos;

import lombok.Getter;
import lombok.Setter;

// Corpo do POST /login: {"nomeUsuario": "...", "senha": "..."}
@Getter
@Setter
public class LoginRequisicao {
	private String nomeUsuario;
	private String senha;
}
