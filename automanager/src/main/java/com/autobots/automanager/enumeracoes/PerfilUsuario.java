package com.autobots.automanager.enumeracoes;

import java.util.Collection;

// Perfis da Tabela 1 da atividade (ADMINISTRADOR, GERENTE, VENDEDOR, CLIENTE).
// FORNECEDOR continua existindo porque a base (atividade 3) usa fornecedores nas mercadorias,
// mas ele não tem autorização nenhuma na API.
public enum PerfilUsuario {
	ADMINISTRADOR, GERENTE, VENDEDOR, CLIENTE, FORNECEDOR;

	// funcionário = quem trabalha na empresa (pode constar como funcionário de uma venda)
	public static boolean ehFuncionario(Collection<PerfilUsuario> perfis) {
		return perfis.contains(ADMINISTRADOR) || perfis.contains(GERENTE) || perfis.contains(VENDEDOR);
	}
}
