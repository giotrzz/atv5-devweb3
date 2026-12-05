package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.CredencialControle;
import com.autobots.automanager.controles.UsuarioControle;
import com.autobots.automanager.controles.VeiculoControle;
import com.autobots.automanager.entitades.Credencial;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Veiculo;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkUsuario implements AdicionadorLink<Usuario> {
	@Autowired
	private AdicionadorLinkVeiculo linkVeiculo;
	@Autowired
	private AdicionadorLinkCredencial linkCredencial;

	@Override
	public void adicionarLink(List<Usuario> lista) {
		for (Usuario objeto : lista) {
			adicionarSelf(objeto);
		}
	}

	public void adicionarSelf(Usuario objeto) {
		if (objeto.getId() != null) {
			objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).obterUsuario(objeto.getId())).withSelfRel());
		}
	}

	@Override
	public void adicionarLink(Usuario objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		adicionarSelf(objeto);
		objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).obterUsuarios()).withRel("usuarios"));
		objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).atualizarUsuario(null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(UsuarioControle.class).excluirUsuario(id)).withRel("excluir"));
		objeto.adicionarUnico(
				linkTo(methodOn(CredencialControle.class).cadastrarCredencial(id, null)).withRel("cadastrar-credencial"));
		objeto.adicionarUnico(
				linkTo(methodOn(VeiculoControle.class).cadastrarVeiculo(id, null)).withRel("cadastrar-veiculo"));
		for (Veiculo veiculo : objeto.getVeiculos()) {
			linkVeiculo.adicionarSelf(veiculo);
		}
		for (Credencial credencial : objeto.getCredenciais()) {
			linkCredencial.adicionarSelf(credencial);
		}
	}
}
