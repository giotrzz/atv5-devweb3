package com.autobots.automanager.modelos;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.autobots.automanager.adaptadores.UserDetailsImpl;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.enumeracoes.PerfilUsuario;

// Regras de autorização que dependem do dado (não só da rota). O @PreAuthorize decide se o perfil
// pode chamar o endpoint; aqui se decide, por exemplo, em quais usuários ele pode mexer.
public final class Permissoes {
	// perfis que o gerente pode administrar (Tabela 1)
	private static final Set<PerfilUsuario> GERENCIAVEIS_PELO_GERENTE = EnumSet.of(PerfilUsuario.GERENTE,
			PerfilUsuario.VENDEDOR, PerfilUsuario.CLIENTE);

	private Permissoes() {
	}

	// usuário autenticado na requisição atual (null se não houver)
	public static Usuario logado() {
		Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
		if (autenticacao != null && autenticacao.getPrincipal() instanceof UserDetailsImpl) {
			return ((UserDetailsImpl) autenticacao.getPrincipal()).getUsuario();
		}
		return null;
	}

	public static boolean tem(PerfilUsuario perfil) {
		Usuario usuario = logado();
		return usuario != null && usuario.getPerfis().contains(perfil);
	}

	public static boolean ehProprio(Usuario outro) {
		Usuario usuario = logado();
		return usuario != null && outro != null && usuario.getId() != null && usuario.getId().equals(outro.getId());
	}

	// Pode o usuário logado criar/alterar/apagar um usuário que tenha estes perfis?
	// Administrador: qualquer um. Gerente: gerente, vendedor e cliente. Vendedor: somente cliente.
	// Cliente e fornecedor: ninguém. Todos os perfis do alvo precisam ser permitidos.
	public static boolean podeGerenciar(Collection<PerfilUsuario> perfisAlvo) {
		if (tem(PerfilUsuario.ADMINISTRADOR)) {
			return true;
		}
		if (perfisAlvo == null || perfisAlvo.isEmpty()) {
			return false;
		}
		if (tem(PerfilUsuario.GERENTE)) {
			return GERENCIAVEIS_PELO_GERENTE.containsAll(perfisAlvo);
		}
		if (tem(PerfilUsuario.VENDEDOR)) {
			return perfisAlvo.stream().allMatch(perfil -> perfil == PerfilUsuario.CLIENTE);
		}
		return false;
	}
}
