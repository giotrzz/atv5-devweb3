package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.MercadoriaControle;
import com.autobots.automanager.entitades.Mercadoria;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkMercadoria implements AdicionadorLink<Mercadoria> {

	@Override
	public void adicionarLink(List<Mercadoria> lista) {
		for (Mercadoria objeto : lista) {
			adicionarSelf(objeto);
		}
	}

	// link próprio, usado também quando a mercadoria aparece dentro de outro recurso
	public void adicionarSelf(Mercadoria objeto) {
		if (objeto.getId() != null) {
			objeto.adicionarUnico(linkTo(methodOn(MercadoriaControle.class).obterMercadoria(objeto.getId()))
					.withSelfRel());
		}
	}

	@Override
	public void adicionarLink(Mercadoria objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		adicionarSelf(objeto);
		objeto.adicionarUnico(linkTo(methodOn(MercadoriaControle.class).obterMercadorias()).withRel("mercadorias"));
		objeto.adicionarUnico(linkTo(methodOn(MercadoriaControle.class).atualizarMercadoria(null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(MercadoriaControle.class).excluirMercadoria(id)).withRel("excluir"));
	}
}
