package com.autobots.automanager.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.automanager.entitades.Servico;

public interface ServicoRepositorio extends JpaRepository<Servico, Long> {
}
