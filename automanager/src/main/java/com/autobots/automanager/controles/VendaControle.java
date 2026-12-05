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
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Veiculo;
import com.autobots.automanager.entitades.Venda;
import com.autobots.automanager.enumeracoes.PerfilUsuario;
import com.autobots.automanager.modelos.AdicionadorLinkVenda;
import com.autobots.automanager.modelos.Permissoes;
import com.autobots.automanager.modelos.VendaRequisicao;
import com.autobots.automanager.repositorios.EmpresaRepositorio;
import com.autobots.automanager.repositorios.VendaRepositorio;

@RestController
public class VendaControle {
	@Autowired
	private VendaRepositorio repositorio;
	@Autowired
	private EmpresaRepositorio empresaRepositorio;
	@Autowired
	private AdicionadorLinkVenda adicionadorLink;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/venda/{id}")
	public ResponseEntity<Venda> obterVenda(@PathVariable long id) {
		Optional<Venda> venda = repositorio.findById(id);
		if (!venda.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!podeVer(venda.get())) {
			return new ResponseEntity<>(HttpStatus.FORBIDDEN);
		}
		adicionadorLink.adicionarLink(venda.get());
		return new ResponseEntity<>(venda.get(), HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')")
	@GetMapping("/vendas")
	public ResponseEntity<List<Venda>> obterVendas() {
		// vendedor vê as vendas que fez; cliente vê as vendas em que foi o consumidor
		List<Venda> vendas = repositorio.findAll().stream().filter(this::podeVer).collect(Collectors.toList());
		if (vendas.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		adicionadorLink.adicionarLink(vendas);
		return new ResponseEntity<>(vendas, HttpStatus.OK);
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')")
	@PostMapping("/venda/cadastro/{empresaId}")
	public ResponseEntity<?> cadastrarVenda(@PathVariable long empresaId, @RequestBody VendaRequisicao requisicao) {
		Optional<Empresa> empresa = empresaRepositorio.findById(empresaId);
		if (!empresa.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		if (!Permissoes.tem(PerfilUsuario.ADMINISTRADOR) && !Permissoes.tem(PerfilUsuario.GERENTE)) {
			// vendedor só registra vendas feitas por ele mesmo
			Usuario logado = Permissoes.logado();
			if (requisicao.getFuncionarioId() == null) {
				requisicao.setFuncionarioId(logado.getId());
			} else if (!logado.getId().equals(requisicao.getFuncionarioId())) {
				return new ResponseEntity<>(HttpStatus.FORBIDDEN);
			}
		}
		if (requisicao.getIdentificacao() == null || requisicao.getIdentificacao().isBlank()) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Venda venda = new Venda();
		if (!montar(empresa.get(), venda, requisicao)) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		venda.setIdentificacao(requisicao.getIdentificacao());
		venda.setCadastro(new java.util.Date());
		try {
			Venda salva = repositorio.save(venda);
			empresa.get().getVendas().add(salva);
			empresaRepositorio.save(empresa.get());
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.CREATED);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	// PUT substitui cliente, funcionário, veículo, mercadorias e serviços pelos informados
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@PutMapping("/venda/atualizar/{id}")
	public ResponseEntity<?> atualizarVenda(@PathVariable long id, @RequestBody VendaRequisicao requisicao) {
		Optional<Venda> encontrada = repositorio.findById(id);
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Optional<Empresa> empresa = empresaRepositorio.findByVendasId(id);
		if (!empresa.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		// valida em uma venda temporária; só aplica na venda real se estiver tudo certo
		Venda temporaria = new Venda();
		if (!montar(empresa.get(), temporaria, requisicao)) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		Venda venda = encontrada.get();
		venda.setCliente(temporaria.getCliente());
		venda.setFuncionario(temporaria.getFuncionario());
		venda.setVeiculo(temporaria.getVeiculo());
		venda.getMercadorias().clear();
		venda.getMercadorias().addAll(temporaria.getMercadorias());
		venda.getServicos().clear();
		venda.getServicos().addAll(temporaria.getServicos());
		if (requisicao.getIdentificacao() != null && !requisicao.getIdentificacao().isBlank()) {
			venda.setIdentificacao(requisicao.getIdentificacao());
		}
		try {
			Venda salva = repositorio.save(venda);
			adicionadorLink.adicionarLink(salva);
			return new ResponseEntity<>(salva, HttpStatus.OK);
		} catch (DataIntegrityViolationException e) {
			return new ResponseEntity<>(HttpStatus.CONFLICT);
		}
	}

	@Transactional
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@DeleteMapping("/venda/excluir/{id}")
	public ResponseEntity<?> excluirVenda(@PathVariable long id) {
		Optional<Venda> encontrada = repositorio.findById(id);
		if (!encontrada.isPresent()) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
		Optional<Empresa> empresa = empresaRepositorio.findByVendasId(id);
		if (empresa.isPresent()) {
			// orphanRemoval em Empresa.vendas apaga a venda do banco
			empresa.get().getVendas().removeIf(item -> item.getId().equals(id));
		} else {
			repositorio.delete(encontrada.get());
		}
		return new ResponseEntity<>(HttpStatus.OK);
	}

	// Administrador e gerente veem todas as vendas; vendedor só as suas; cliente só as dele
	private boolean podeVer(Venda venda) {
		return Permissoes.tem(PerfilUsuario.ADMINISTRADOR) || Permissoes.tem(PerfilUsuario.GERENTE)
				|| (Permissoes.tem(PerfilUsuario.VENDEDOR) && Permissoes.ehProprio(venda.getFuncionario()))
				|| (Permissoes.tem(PerfilUsuario.CLIENTE) && Permissoes.ehProprio(venda.getCliente()));
	}

	// Preenche a venda a partir dos ids, garantindo que tudo pertence à empresa e que os perfis estão corretos.
	// Devolve false quando alguma regra é violada.
	private boolean montar(Empresa empresa, Venda venda, VendaRequisicao r) {
		if (r.getClienteId() == null || r.getFuncionarioId() == null) {
			return false;
		}
		Usuario cliente = empresa.getUsuarios().stream().filter(u -> u.getId().equals(r.getClienteId())).findFirst()
				.orElse(null);
		Usuario funcionario = empresa.getUsuarios().stream().filter(u -> u.getId().equals(r.getFuncionarioId()))
				.findFirst().orElse(null);
		if (cliente == null || !cliente.getPerfis().contains(PerfilUsuario.CLIENTE)) {
			return false;
		}
		if (funcionario == null || !PerfilUsuario.ehFuncionario(funcionario.getPerfis())) {
			return false;
		}
		venda.setCliente(cliente);
		venda.setFuncionario(funcionario);

		if (r.getVeiculoId() != null) {
			// o veículo precisa pertencer ao cliente da venda
			Veiculo veiculo = cliente.getVeiculos().stream().filter(v -> v.getId().equals(r.getVeiculoId()))
					.findFirst().orElse(null);
			if (veiculo == null) {
				return false;
			}
			venda.setVeiculo(veiculo);
		}

		venda.getMercadorias().clear();
		for (Long mercadoriaId : r.getMercadoriasIds()) {
			Mercadoria mercadoria = empresa.getMercadorias().stream().filter(m -> m.getId().equals(mercadoriaId))
					.findFirst().orElse(null);
			if (mercadoria == null) {
				return false;
			}
			venda.getMercadorias().add(mercadoria);
		}
		venda.getServicos().clear();
		for (Long servicoId : r.getServicosIds()) {
			Servico servico = empresa.getServicos().stream().filter(s -> s.getId().equals(servicoId)).findFirst()
					.orElse(null);
			if (servico == null) {
				return false;
			}
			venda.getServicos().add(servico);
		}
		// uma venda precisa ter pelo menos uma mercadoria ou um serviço
		return !(venda.getMercadorias().isEmpty() && venda.getServicos().isEmpty());
	}
}
