package com.autobots.automanager.modelos;

import java.util.Set;

import com.autobots.automanager.entitades.Email;

public class EmailAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();

	public void atualizar(Email email, Email atualizacao) {
		if (atualizacao != null && !verificador.verificar(atualizacao.getEndereco())) {
			email.setEndereco(atualizacao.getEndereco());
		}
	}

	public void atualizar(Set<Email> emails, Set<Email> atualizacoes) {
		if (atualizacoes == null) {
			return;
		}
		for (Email atualizacao : atualizacoes) {
			if (atualizacao.getId() == null) {
				if (!verificador.verificar(atualizacao.getEndereco())) {
					emails.add(atualizacao);
				}
				continue;
			}
			for (Email email : emails) {
				if (atualizacao.getId().equals(email.getId())) {
					atualizar(email, atualizacao);
				}
			}
		}
	}
}
