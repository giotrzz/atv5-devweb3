package com.autobots.automanager.adaptadores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autobots.automanager.entitades.CredencialUsuarioSenha;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.repositorios.CredencialUsuarioSenhaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
	@Autowired
	private CredencialUsuarioSenhaRepositorio repositorioCredencial;
	@Autowired
	private UsuarioRepositorio repositorioUsuario;

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String nomeUsuario) throws UsernameNotFoundException {
		CredencialUsuarioSenha credencial = repositorioCredencial.findByNomeUsuario(nomeUsuario)
				.orElseThrow(() -> new UsernameNotFoundException(nomeUsuario));
		Usuario usuario = repositorioUsuario.findByCredenciaisId(credencial.getId())
				.orElseThrow(() -> new UsernameNotFoundException(nomeUsuario));
		return new UserDetailsImpl(usuario, credencial);
	}
}
