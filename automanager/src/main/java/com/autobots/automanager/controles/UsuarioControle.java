package com.autobots.automanager.controles;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.modelos.AdicionadorLinkUsuario;
import com.autobots.automanager.modelos.CodificadorSenha;
import com.autobots.automanager.modelos.Permissoes;
import com.autobots.automanager.modelos.UsuarioAtualizador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@RestController
public class UsuarioControle {
	@Autowired
	private UsuarioRepositorio repositorio;
	@Autowired
	private EmpresaRepositorio empresaRepositorio;
	@Autowired
	private VendaRepositorio vendaRepositorio;
	@Autowired
	private AdicionadorLinkUsuario adicionadorLink;
	@Autowired
	private CodificadorSenha codificadorSenha;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/usuario/{id}")
	public ResponseEntity<Usuario> obterUsuario(@PathVariable long id) {
		Optional<Usuario> usuario = repositorio.findById(id);
		if (!usuario.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.ehProprio(usuario.get()) && !Permissoes.podeGerenciar(usuario.get().getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		adicionadorLink.adicionarLink(usuario.get());
		return new ResponseEntity<>(usuario.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/usuarios")
	public ResponseEntity<List<Usuario>> obterUsuarios() {
		// cada perfil enxerga somente o que a Tabela 1 permite (cliente vê apenas o próprio cadastro)
		List<Usuario> usuarios = repositorio.findAll().stream()
				.filter(u -> Permissoes.ehProprio(u) || Permissoes.podeGerenciar(u.getPerfis()))
				.collect(Collectors.toList());
		if (usuarios.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(usuarios);
		return new ResponseEntity<>(usuarios, HttpStatus.OK);
	}

	// O usuário já nasce associado a uma empresa. Perfis possíveis: ADMINISTRADOR, GERENTE, VENDEDOR, CLIENTE, FORNECEDOR
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PostMapping("/usuario/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarUsuario(@PathVariable long empresaId, @RequestBody Usuario usuario) {
		Optional<Empresa> empresa = empresaRepositorio.findById(empresaId);
		if (!empresa.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (usuario.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		if (usuario.getNome() == null || usuario.getNome().isBlank() || usuario.getPerfis().isEmpty()) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		// ninguém cria um usuário de perfil acima do que pode gerenciar (ex.: vendedor só cria cliente)
		if (!Permissoes.podeGerenciar(usuario.getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		// senhas das credenciais enviadas junto com o usuário vão para o banco com BCrypt
		codificadorSenha.codificar(usuario);
		// veículos, mercadorias e vendas têm endpoints próprios
		usuario.getVeiculos().clear();
		usuario.getMercadorias().clear();
		usuario.getVendas().clear();
		try {
			Usuario salvo = repositorio.save(usuario);
			empresa.get().getUsuarios().add(salvo);
			empresaRepositorio.save(empresa.get());
			adicionadorLink.adicionarLink(salvo);
			return new ResponseEntity<>(salvo, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PutMapping("/usuario/atualizar")
	public ResponseEntity<?> atualizarUsuario(@RequestBody Usuario atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Optional<Usuario> encontrado = repositorio.findById(atualizacao.getId());
		if (!encontrado.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		// precisa poder gerenciar o usuário atual e também os perfis novos (evita se promover a administrador)
		if (!Permissoes.podeGerenciar(encontrado.get().getPerfis())
				|| (atualizacao.getPerfis() != null && !atualizacao.getPerfis().isEmpty()
						&& !Permissoes.podeGerenciar(atualizacao.getPerfis()))) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		try {
			Usuario usuario = encontrado.get();
			new UsuarioAtualizador().atualizar(usuario, atualizacao);
			Usuario salvo = repositorio.save(usuario);
			adicionadorLink.adicionarLink(salvo);
			return new ResponseEntity<>(salvo, HttpStatus.OK);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@Transactional
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@DeleteMapping("/usuario/excluir/{id}")
	public ResponseEntity<?> excluirUsuario(@PathVariable long id) {
		Optional<Usuario> encontrado = repositorio.findById(id);
		if (!encontrado.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.podeGerenciar(encontrado.get().getPerfis())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		// usuário que já participou de vendas não pode ser apagado
		if (vendaRepositorio.existsByClienteId(id) || vendaRepositorio.existsByFuncionarioId(id)) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		Usuario usuario = encontrado.get();
		Optional<Empresa> empresa = empresaRepositorio.findByUsuariosId(id);
		if (empresa.isPresent()) {
			empresa.get().getUsuarios().removeIf(item -> item.getId().equals(id));
		}
		repositorio.delete(usuario);
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
