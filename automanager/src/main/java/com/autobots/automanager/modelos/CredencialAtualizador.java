package com.autobots.automanager.modelos;

import com.autobots.automanager.entitades.Credencial;
import com.autobots.automanager.entitades.CredencialCodigoBarra;
import com.autobots.automanager.entitades.CredencialUsuarioSenha;

public class CredencialAtualizador {
	private StringVerificadorNulo verificador = new StringVerificadorNulo();

	public void atualizar(Credencial credencial, Credencial atualizacao) {
		// "inativo" é boolean simples: o valor enviado na atualização é sempre aplicado
		credencial.setInativo(atualizacao.isInativo());
		if (atualizacao.getUltimoAcesso() != null) {
			credencial.setUltimoAcesso(atualizacao.getUltimoAcesso());
		}
		if (credencial instanceof CredencialUsuarioSenha && atualizacao instanceof CredencialUsuarioSenha) {
			CredencialUsuarioSenha atual = (CredencialUsuarioSenha) credencial;
			CredencialUsuarioSenha nova = (CredencialUsuarioSenha) atualizacao;
			if (!verificador.verificar(nova.getNomeUsuario())) {
				atual.setNomeUsuario(nova.getNomeUsuario());
			}
			if (!verificador.verificar(nova.getSenha())) {
				atual.setSenha(nova.getSenha());
			}
		} else if (credencial instanceof CredencialCodigoBarra && atualizacao instanceof CredencialCodigoBarra) {
			CredencialCodigoBarra nova = (CredencialCodigoBarra) atualizacao;
			if (nova.getCodigo() != 0) {
				((CredencialCodigoBarra) credencial).setCodigo(nova.getCodigo());
			}
		}
	}
}
