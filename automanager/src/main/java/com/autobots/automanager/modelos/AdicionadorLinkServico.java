package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.ServicoControle;
import com.autobots.automanager.entitades.Servico;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkServico implements AdicionadorLink<Servico> {

	@Override
	public void adicionarLink(List<Servico> lista) {
		for (Servico objeto : lista) {
			adicionarSelf(objeto);
		}
	}

	public void adicionarSelf(Servico objeto) {
		if (objeto.getId() != null) {
			objeto.adicionarUnico(linkTo(methodOn(ServicoControle.class).obterServico(objeto.getId())).withSelfRel());
		}
	}

	@Override
	public void adicionarLink(Servico objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		adicionarSelf(objeto);
		objeto.adicionarUnico(linkTo(methodOn(ServicoControle.class).obterServicos()).withRel("servicos"));
		objeto.adicionarUnico(linkTo(methodOn(ServicoControle.class).atualizarServico(null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(ServicoControle.class).excluirServico(id)).withRel("excluir"));
	}
}
