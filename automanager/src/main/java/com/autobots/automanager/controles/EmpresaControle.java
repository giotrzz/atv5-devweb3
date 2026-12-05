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
import com.autobots.automanager.modelos.AdicionadorLinkEmpresa;
import com.autobots.automanager.modelos.EmpresaAtualizador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@RestController
public class EmpresaControle {
	@Autowired
	private EmpresaRepositorio repositorio;
	@Autowired
	private VendaRepositorio vendaRepositorio;
	@Autowired
	private AdicionadorLinkEmpresa adicionadorLink;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresa/{id}")
	public ResponseEntity<Empresa> obterEmpresa(@PathVariable long id) {
		Optional<Empresa> empresa = repositorio.findById(id);
		if (!empresa.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(empresa.get());
		return new ResponseEntity<>(empresa.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresas")
	public ResponseEntity<List<Empresa>> obterEmpresas() {
		List<Empresa> empresas = repositorio.findAll();
		if (empresas.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(empresas);
		return new ResponseEntity<>(empresas, HttpStatus.OK);
	}

	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@PostMapping("/empresa/cadastro")
	public ResponseEntity<?> cadastrarEmpresa(@RequestBody Empresa empresa) {
		if (empresa.getId() != null || empresa.getRazaoSocial() == null || empresa.getRazaoSocial().isBlank()) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		// usuários, mercadorias, serviços e vendas são cadastrados pelos seus próprios endpoints
		empresa.getUsuarios().clear();
		empresa.getMercadorias().clear();
		empresa.getServicos().clear();
		empresa.getVendas().clear();
		if (empresa.getCadastro() == null) {
			empresa.setCadastro(new java.util.Date());
		}
		try {
			Empresa salva = repositorio.save(empresa);
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@PutMapping("/empresa/atualizar")
	public ResponseEntity<?> atualizarEmpresa(@RequestBody Empresa atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Optional<Empresa> encontrada = repositorio.findById(atualizacao.getId());
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		try {
			Empresa empresa = encontrada.get();
			new EmpresaAtualizador().atualizar(empresa, atualizacao);
			Empresa salva = repositorio.save(empresa);
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.OK);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@Transactional
	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@DeleteMapping("/empresa/excluir/{id}")
	public ResponseEntity<?> excluirEmpresa(@PathVariable long id) {
		Optional<Empresa> encontrada = repositorio.findById(id);
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Empresa empresa = encontrada.get();
		// as vendas referenciam usuários, mercadorias e serviços: são apagadas primeiro
		empresa.getVendas().clear();
		vendaRepositorio.flush();
		repositorio.delete(empresa);
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
