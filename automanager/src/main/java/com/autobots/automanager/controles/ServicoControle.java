package com.autobots.automanager.controles;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.modelos.AdicionadorLinkServico;
import com.autobots.automanager.modelos.ServicoAtualizador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.ServicoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@RestController
public class ServicoControle {
	@Autowired
	private ServicoRepositorio repositorio;
	@Autowired
	private EmpresaRepositorio empresaRepositorio;
	@Autowired
	private VendaRepositorio vendaRepositorio;
	@Autowired
	private AdicionadorLinkServico adicionadorLink;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@GetMapping("/servico/{id}")
	public ResponseEntity<Servico> obterServico(@PathVariable long id) {
		Optional<Servico> servico = repositorio.findById(id);
		if (!servico.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(servico.get());
		return new ResponseEntity<>(servico.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@GetMapping("/servicos")
	public ResponseEntity<List<Servico>> obterServicos() {
		List<Servico> servicos = repositorio.findAll();
		if (servicos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(servicos);
		return new ResponseEntity<>(servicos, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@PostMapping("/servico/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarServico(@PathVariable long empresaId, @RequestBody Servico servico) {
		Optional<Empresa> empresa = empresaRepositorio.findById(empresaId);
		if (!empresa.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (servico.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		if (servico.getNome() == null || servico.getNome().isBlank()) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		try {
			Servico salvo = repositorio.save(servico);
			empresa.get().getServicos().add(salvo);
			empresaRepositorio.save(empresa.get());
			adicionadorLink.adicionarLink(salvo);
			return new ResponseEntity<>(salvo, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@PutMapping("/servico/atualizar")
	public ResponseEntity<?> atualizarServico(@RequestBody Servico atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Optional<Servico> encontrado = repositorio.findById(atualizacao.getId());
		if (!encontrado.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Servico servico = encontrado.get();
		new ServicoAtualizador().atualizar(servico, atualizacao);
		Servico salvo = repositorio.save(servico);
		adicionadorLink.adicionarLink(salvo);
		return new ResponseEntity<>(salvo, HttpStatus.OK);
	}

	@Transactional
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@DeleteMapping("/servico/excluir/{id}")
	public ResponseEntity<?> excluirServico(@PathVariable long id) {
		Optional<Servico> encontrado = repositorio.findById(id);
		if (!encontrado.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (vendaRepositorio.existsByServicosId(id)) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		Optional<Empresa> empresa = empresaRepositorio.findByServicosId(id);
		if (empresa.isPresent()) {
			empresa.get().getServicos().removeIf(item -> item.getId().equals(id));
		}
		repositorio.delete(encontrado.get());
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
