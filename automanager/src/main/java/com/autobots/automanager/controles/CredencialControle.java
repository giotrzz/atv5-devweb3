package com.autobots.automanager.controles;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entitades.Credencial;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.modelos.AdicionadorLinkCredencial;
import com.autobots.automanager.modelos.CodificadorSenha;
import com.autobots.automanager.modelos.Permissoes;
import com.autobots.automanager.modelos.CredencialAtualizador;
import com.autobots.automanager.repositorios.CredencialRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;

@RestController
public class CredencialControle {
	@Autowired
	private CredencialRepositorio repositorio;
	@Autowired
	private UsuarioRepositorio usuarioRepositorio;
	@Autowired
	private AdicionadorLinkCredencial adicionadorLink;
	@Autowired
	private CodificadorSenha codificadorSenha;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/credencial/{id}")
	public ResponseEntity<Credencial> obterCredencial(@PathVariable long id) {
		Optional<Credencial> credencial = repositorio.findById(id);
		if (!credencial.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Optional<Usuario> dono = usuarioRepositorio.findByCredenciaisId(id);
		if (!dono.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.ehProprio(dono.get()) && !Permissoes.podeGerenciar(dono.get().getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		adicionadorLink.adicionarLink(credencial.get());
		return new ResponseEntity<>(credencial.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasRole('ADMINISTRADOR')")
	@GetMapping("/credenciais")
	public ResponseEntity<List<Credencial>> obterCredenciais() {
		List<Credencial> credenciais = repositorio.findAll();
		if (credenciais.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(credenciais);
		return new ResponseEntity<>(credenciais, HttpStatus.OK);
	}

	// O JSON precisa do campo "tipo": "usuario-senha" ou "codigo-barra"
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PostMapping("/credencial/cadastro/{usuarioId}")
	public ResponseEntity<?> cadastrarCredencial(@PathVariable long usuarioId, @RequestBody Credencial credencial) {
		Optional<Usuario> usuario = usuarioRepositorio.findById(usuarioId);
		if (!usuario.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.podeGerenciar(usuario.get().getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		if (credencial.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		// a senha vai para o banco com BCrypt
		codificadorSenha.codificar(credencial);
		if (credencial.getCriacao() == null) {
			credencial.setCriacao(new Date());
		}
		try {
			Credencial salva = repositorio.save(credencial);
			usuario.get().getCredenciais().add(salva);
			usuarioRepositorio.save(usuario.get());
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			// nome de usuário ou código de barras já usados, ou campos obrigatórios ausentes
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PutMapping("/credencial/atualizar")
	public ResponseEntity<?> atualizarCredencial(@RequestBody Credencial atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Optional<Credencial> encontrada = repositorio.findById(atualizacao.getId());
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Optional<Usuario> dono = usuarioRepositorio.findByCredenciaisId(atualizacao.getId());
		if (!dono.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.podeGerenciar(dono.get().getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		Credencial credencial = encontrada.get();
		// não é permitido trocar o tipo da credencial
		if (!credencial.getClass().equals(atualizacao.getClass())) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		// a nova senha (se enviada) vai para o banco com BCrypt
		codificadorSenha.codificar(atualizacao);
		try {
			new CredencialAtualizador().atualizar(credencial, atualizacao);
			Credencial salva = repositorio.save(credencial);
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.OK);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@Transactional
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@DeleteMapping("/credencial/excluir/{id}")
	public ResponseEntity<?> excluirCredencial(@PathVariable long id) {
		Optional<Usuario> dono = usuarioRepositorio.findByCredenciaisId(id);
		if (!dono.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.podeGerenciar(dono.get().getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		// orphanRemoval em Usuario.credenciais apaga a credencial do banco
		dono.get().getCredenciais().removeIf(item -> item.getId().equals(id));
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
