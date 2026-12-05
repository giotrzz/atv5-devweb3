package com.autobots.automanager.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autobots.automanager.entitades.Empresa;

public interface EmpresaRepositorio extends JpaRepository<Empresa, Long> {
	Optional<Empresa> findByUsuariosId(Long id);

	Optional<Empresa> findByMercadoriasId(Long id);

	Optional<Empresa> findByServicosId(Long id);

	Optional<Empresa> findByVendasId(Long id);
}
