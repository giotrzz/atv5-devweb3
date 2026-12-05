package com.autobots.automanager.modelos;

import java.util.Set;

import com.autobots.automanager.entitades.Telefone;

public class TelefoneAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();

	public void atualizar(Telefone telefone, Telefone atualizacao) {
		if (atualizacao != null) {
			if (!verificador.verificar(atualizacao.getDdd())) {
				telefone.setDdd(atualizacao.getDdd());
			}
			if (!verificador.verificar(atualizacao.getNumero())) {
				telefone.setNumero(atualizacao.getNumero());
			}
		}
	}

	// com id: atualiza o telefone existente; sem id: cadastra um novo
	public void atualizar(Set<Telefone> telefones, Set<Telefone> atualizacoes) {
		if (atualizacoes == null) {
			return;
		}
		for (Telefone atualizacao : atualizacoes) {
			if (atualizacao.getId() == null) {
				if (!verificador.verificar(atualizacao.getDdd()) && !verificador.verificar(atualizacao.getNumero())) {
					telefones.add(atualizacao);
				}
				continue;
			}
			for (Telefone telefone : telefones) {
				if (atualizacao.getId().equals(telefone.getId())) {
					atualizar(telefone, atualizacao);
				}
			}
		}
	}
}
