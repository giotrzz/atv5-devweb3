package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.CredencialControle;
import com.autobots.automanager.entitades.Credencial;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkCredencial implements AdicionadorLink<Credencial> {

	@Override
	public void adicionarLink(List<Credencial> lista) {
		for (Credencial objeto : lista) {
			adicionarSelf(objeto);
		}
	}

	public void adicionarSelf(Credencial objeto) {
		if (objeto.getId() != null) {
			objeto.adicionarUnico(
					linkTo(methodOn(CredencialControle.class).obterCredencial(objeto.getId())).withSelfRel());
		}
	}

	@Override
	public void adicionarLink(Credencial objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		adicionarSelf(objeto);
		objeto.adicionarUnico(linkTo(methodOn(CredencialControle.class).obterCredenciais()).withRel("credenciais"));
		objeto.adicionarUnico(linkTo(methodOn(CredencialControle.class).atualizarCredencial(null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(CredencialControle.class).excluirCredencial(id)).withRel("excluir"));
	}
}
