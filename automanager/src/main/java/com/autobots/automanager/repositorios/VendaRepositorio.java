package com.autobots.automanager.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.automanager.entitades.Venda;

public interface VendaRepositorio extends JpaRepository<Venda, Long> {
	boolean existsByClienteId(Long id);

	boolean existsByFuncionarioId(Long id);

	boolean existsByVeiculoId(Long id);

	boolean existsByMercadoriasId(Long id);

	boolean existsByServicosId(Long id);
}
