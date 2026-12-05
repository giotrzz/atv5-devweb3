package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.UsuarioControle;
import com.autobots.automanager.controles.VeiculoControle;
import com.autobots.automanager.entitades.Veiculo;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkVeiculo implements AdicionadorLink<Veiculo> {

	@Override
	public void adicionarLink(List<Veiculo> lista) {
		for (Veiculo objeto : lista) {
			adicionarSelf(objeto);
		}
	}

	public void adicionarSelf(Veiculo objeto) {
		if (objeto.getId() != null) {
			objeto.adicionarUnico(linkTo(methodOn(VeiculoControle.class).obterVeiculo(objeto.getId())).withSelfRel());
		}
	}

	@Override
	public void adicionarLink(Veiculo objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		adicionarSelf(objeto);
		objeto.adicionarUnico(linkTo(methodOn(VeiculoControle.class).obterVeiculos()).withRel("veiculos"));
		objeto.adicionarUnico(linkTo(methodOn(VeiculoControle.class).atualizarVeiculo(null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(VeiculoControle.class).excluirVeiculo(id)).withRel("excluir"));
		if (objeto.getProprietario() != null) {
			objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).obterUsuario(objeto.getProprietario().getId()))
					.withRel("proprietario"));
		}
	}
}
