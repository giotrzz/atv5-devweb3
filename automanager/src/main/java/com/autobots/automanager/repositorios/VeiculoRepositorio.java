package com.autobots.automanager.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.automanager.entitades.Veiculo;

public interface VeiculoRepositorio extends JpaRepository<Veiculo, Long> {
}
