package com.autobots.automanager.modelos;

import java.util.Set;

import com.autobots.automanager.entitades.Documento;

public class DocumentoAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();

	public void atualizar(Documento documento, Documento atualizacao) {
		if (atualizacao != null) {
			if (atualizacao.getTipo() != null) {
				documento.setTipo(atualizacao.getTipo());
			}
			if (atualizacao.getDataEmissao() != null) {
				documento.setDataEmissao(atualizacao.getDataEmissao());
			}
			if (!verificador.verificar(atualizacao.getNumero())) {
				documento.setNumero(atualizacao.getNumero());
			}
		}
	}

	public void atualizar(Set<Documento> documentos, Set<Documento> atualizacoes) {
		if (atualizacoes == null) {
			return;
		}
		for (Documento atualizacao : atualizacoes) {
			if (atualizacao.getId() == null) {
				if (atualizacao.getTipo() != null && atualizacao.getDataEmissao() != null
						&& !verificador.verificar(atualizacao.getNumero())) {
					documentos.add(atualizacao);
				}
				continue;
			}
			for (Documento documento : documentos) {
				if (atualizacao.getId().equals(documento.getId())) {
					atualizar(documento, atualizacao);
				}
			}
		}
	}
}
