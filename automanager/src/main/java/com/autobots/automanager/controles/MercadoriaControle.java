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

import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.modelos.AdicionadorLinkMercadoria;
import com.autobots.automanager.modelos.MercadoriaAtualizador;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.MercadoriaRepositorio;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@RestController
public class MercadoriaControle {
	@Autowired
	private MercadoriaRepositorio repositorio;
	@Autowired
	private EmpresaRepositorio empresaRepositorio;
	@Autowired
	private UsuarioRepositorio usuarioRepositorio;
	@Autowired
	private VendaRepositorio vendaRepositorio;
	@Autowired
	private AdicionadorLinkMercadoria adicionadorLink;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@GetMapping("/mercadoria/{id}")
	public ResponseEntity<Mercadoria> obterMercadoria(@PathVariable long id) {
		Optional<Mercadoria> mercadoria = repositorio.findById(id);
		if (!mercadoria.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(mercadoria.get());
		return new ResponseEntity<>(mercadoria.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@GetMapping("/mercadorias")
	public ResponseEntity<List<Mercadoria>> obterMercadorias() {
		List<Mercadoria> mercadorias = repositorio.findAll();
		if (mercadorias.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(mercadorias);
		return new ResponseEntity<>(mercadorias, HttpStatus.OK);
	}

	// Cadastra na empresa; se vier ?fornecedorId=, associa também ao fornecedor (usuário com perfil FORNECEDOR)
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@PostMapping("/mercadoria/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarMercadoria(@PathVariable long empresaId,
			@RequestParam(required = false) Long fornecedorId, @RequestBody Mercadoria mercadoria) {
		Optional<Empresa> empresa = empresaRepositorio.findById(empresaId);
		if (!empresa.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (mercadoria.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		Usuario fornecedor = null;
		if (fornecedorId != null) {
			fornecedor = empresa.get().getUsuarios().stream().filter(u -> u.getId().equals(fornecedorId)).findFirst()
					.orElse(null);
			if (fornecedor == null || !fornecedor.getPerfis().contains(PerfilUsuario.FORNECEDOR)) {
				return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
			}
		}
		if (mercadoria.getNome() == null || mercadoria.getNome().isBlank() || mercadoria.getValidade() == null
				|| mercadoria.getFabricao() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		if (mercadoria.getCadastro() == null) {
			mercadoria.setCadastro(new Date());
		}
		try {
			Mercadoria salva = repositorio.save(mercadoria);
			empresa.get().getMercadorias().add(salva);
			empresaRepositorio.save(empresa.get());
			if (fornecedor != null) {
				fornecedor.getMercadorias().add(salva);
				usuarioRepositorio.save(fornecedor);
			}
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@PutMapping("/mercadoria/atualizar")
	public ResponseEntity<?> atualizarMercadoria(@RequestBody Mercadoria atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Optional<Mercadoria> encontrada = repositorio.findById(atualizacao.getId());
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Mercadoria mercadoria = encontrada.get();
		new MercadoriaAtualizador().atualizar(mercadoria, atualizacao);
		Mercadoria salva = repositorio.save(mercadoria);
		adicionadorLink.adicionarLink(salva);
		return new ResponseEntity<>(salva, HttpStatus.OK);
	}

	@Transactional
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@DeleteMapping("/mercadoria/excluir/{id}")
	public ResponseEntity<?> excluirMercadoria(@PathVariable long id) {
		Optional<Mercadoria> encontrada = repositorio.findById(id);
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (vendaRepositorio.existsByMercadoriasId(id)) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		Optional<Empresa> empresa = empresaRepositorio.findByMercadoriasId(id);
		if (empresa.isPresent()) {
			empresa.get().getMercadorias().removeIf(item -> item.getId().equals(id));
		}
		Optional<Usuario> fornecedor = usuarioRepositorio.findByMercadoriasId(id);
		if (fornecedor.isPresent()) {
			fornecedor.get().getMercadorias().removeIf(item -> item.getId().equals(id));
		}
		repositorio.delete(encontrada.get());
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
