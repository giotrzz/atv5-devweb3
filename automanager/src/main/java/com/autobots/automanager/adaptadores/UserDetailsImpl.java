package com.autobots.automanager.adaptadores;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Usuario;

// Liga o Usuario (e a credencial usada no login) ao Spring Security.
// Cada perfil vira uma autoridade ROLE_<PERFIL>, que é o que hasRole('...') consulta.
public class UserDetailsImpl implements UserDetails {
	private static final long serialVersionUID = 1L;

	private final transient Usuario usuario;
	private final transient CredencialUsuarioSenha credencial;

	public UserDetailsImpl(Usuario usuario, CredencialUsuarioSenha credencial) {
		this.usuario = usuario;
		this.credencial = credencial;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return usuario.getPerfis().stream()
				.map(perfil -> new SimpleGrantedAuthority("ROLE_" + perfil.name()))
				.collect(Collectors.toList());
	}

	@Override
	public String getPassword() {
		return credencial.getSenha();
	}

	@Override
	public String getUsername() {
		return credencial.getNomeUsuario();
	}

	@Override
	public boolean isAccountNonExpired() {
		return true;
	}

	@Override
	public boolean isAccountNonLocked() {
		return true;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return true;
	}

	// credencial marcada como inativa não consegue entrar
	@Override
	public boolean isEnabled() {
		return !credencial.isInativo();
	}
}
