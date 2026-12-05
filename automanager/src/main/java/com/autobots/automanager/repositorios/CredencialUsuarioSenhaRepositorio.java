package com.autobots.automanager.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.automanager.entitades.CredencialUsuarioSenha;

public interface CredencialUsuarioSenhaRepositorio extends JpaRepository<CredencialUsuarioSenha, Long> {
	Optional<CredencialUsuarioSenha> findByNomeUsuario(String nomeUsuario);
}
