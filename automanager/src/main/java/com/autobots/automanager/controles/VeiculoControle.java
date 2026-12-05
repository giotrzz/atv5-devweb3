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

import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Veiculo;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.modelos.AdicionadorLinkVeiculo;
import com.autobots.automanager.modelos.Permissoes;
import com.autobots.automanager.modelos.VeiculoAtualizador;
import com.autobots.automanager.repositorios.UsuarioRepositorio;
import com.autobots.automanager.repositorios.VeiculoRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@RestController
public class VeiculoControle {
	@Autowired
	private VeiculoRepositorio repositorio;
	@Autowired
	private UsuarioRepositorio usuarioRepositorio;
	@Autowired
	private VendaRepositorio vendaRepositorio;
	@Autowired
	private AdicionadorLinkVeiculo adicionadorLink;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/veiculo/{id}")
	public ResponseEntity<Veiculo> obterVeiculo(@PathVariable long id) {
		Optional<Veiculo> veiculo = repositorio.findById(id);
		if (!veiculo.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!podeVer(veiculo.get())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		adicionadorLink.adicionarLink(veiculo.get());
		return new ResponseEntity<>(veiculo.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/veiculos")
	public ResponseEntity<List<Veiculo>> obterVeiculos() {
		List<Veiculo> veiculos = repositorio.findAll().stream().filter(this::podeVer).collect(Collectors.toList());
		if (veiculos.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(veiculos);
		return new ResponseEntity<>(veiculos, HttpStatus.OK);
	}

	// Equipe da loja vê todos os veículos; cliente vê só os dele
	private boolean podeVer(Veiculo veiculo) {
		return Permissoes.tem(PerfilUsuario.ADMINISTRADOR) || Permissoes.tem(PerfilUsuario.GERENTE)
				|| Permissoes.tem(PerfilUsuario.VENDEDOR) || Permissoes.ehProprio(veiculo.getProprietario());
	}

	// O veículo é cadastrado para um usuário com perfil CLIENTE
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PostMapping("/veiculo/cadastro/{usuarioId}")
	public ResponseEntity<?> cadastrarVeiculo(@PathVariable long usuarioId, @RequestBody Veiculo veiculo) {
		Optional<Usuario> proprietario = usuarioRepositorio.findById(usuarioId);
		if (!proprietario.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (veiculo.getId() != null) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		if (!proprietario.get().getPerfis().contains(PerfilUsuario.CLIENTE) || veiculo.getTipo() == null
				|| veiculo.getModelo() == null || veiculo.getPlaca() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		try {
			veiculo.setProprietario(proprietario.get());
			Veiculo salvo = repositorio.save(veiculo);
			proprietario.get().getVeiculos().add(salvo);
			adicionadorLink.adicionarLink(salvo);
			return new ResponseEntity<>(salvo, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PutMapping("/veiculo/atualizar")
	public ResponseEntity<?> atualizarVeiculo(@RequestBody Veiculo atualizacao) {
		if (atualizacao.getId() == null) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Optional<Veiculo> encontrado = repositorio.findById(atualizacao.getId());
		if (!encontrado.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Veiculo veiculo = encontrado.get();
		new VeiculoAtualizador().atualizar(veiculo, atualizacao);
		Veiculo salvo = repositorio.save(veiculo);
		adicionadorLink.adicionarLink(salvo);
		return new ResponseEntity<>(salvo, HttpStatus.OK);
	}

	@Transactional
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@DeleteMapping("/veiculo/excluir/{id}")
	public ResponseEntity<?> excluirVeiculo(@PathVariable long id) {
		Optional<Veiculo> encontrado = repositorio.findById(id);
		if (!encontrado.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (vendaRepositorio.existsByVeiculoId(id)) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
		Veiculo veiculo = encontrado.get();
		if (veiculo.getProprietario() != null) {
			// orphanRemoval em Usuario.veiculos apaga o veículo do banco
			veiculo.getProprietario().getVeiculos().removeIf(item -> item.getId().equals(id));
		} else {
			repositorio.delete(veiculo);
		}
		return new ResponseEntity<>(HttpStatus.OK);
	}
}
