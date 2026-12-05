package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.UsuarioControle;
import com.autobots.automanager.controles.VeiculoControle;
import com.autobots.automanager.controles.VendaControle;
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.entitades.Venda;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkVenda implements AdicionadorLink<Venda> {
	@Autowired
	private AdicionadorLinkMercadoria linkMercadoria;
	@Autowired
	private AdicionadorLinkServico linkServico;

	@Override
	public void adicionarLink(List<Venda> lista) {
		for (Venda objeto : lista) {
			adicionarSelf(objeto);
		}
	}

	public void adicionarSelf(Venda objeto) {
		if (objeto.getId() != null) {
			objeto.adicionarUnico(linkTo(methodOn(VendaControle.class).obterVenda(objeto.getId())).withSelfRel());
		}
	}

	@Override
	public void adicionarLink(Venda objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		adicionarSelf(objeto);
		objeto.adicionarUnico(linkTo(methodOn(VendaControle.class).obterVendas()).withRel("vendas"));
		objeto.adicionarUnico(linkTo(methodOn(VendaControle.class).atualizarVenda(id, null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(VendaControle.class).excluirVenda(id)).withRel("excluir"));
		if (objeto.getCliente() != null) {
			objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).obterUsuario(objeto.getCliente().getId()))
					.withRel("cliente"));
		}
		if (objeto.getFuncionario() != null) {
			objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).obterUsuario(objeto.getFuncionario().getId()))
					.withRel("funcionario"));
		}
		if (objeto.getVeiculo() != null) {
			objeto.adicionarUnico(linkTo(methodOn(VeiculoControle.class).obterVeiculo(objeto.getVeiculo().getId()))
					.withRel("veiculo"));
		}
		for (Mercadoria mercadoria : objeto.getMercadorias()) {
			linkMercadoria.adicionarSelf(mercadoria);
		}
		for (Servico servico : objeto.getServicos()) {
			linkServico.adicionarSelf(servico);
		}
	}
}
