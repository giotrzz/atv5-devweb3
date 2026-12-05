package com.autobots.automanager.modelos;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.autobots.automanager.controles.EmpresaControle;
import com.autobots.automanager.controles.MercadoriaControle;
import com.autobots.automanager.controles.ServicoControle;
import com.autobots.automanager.controles.UsuarioControle;
import com.autobots.automanager.controles.VendaControle;
import com.autobots.automanager.entitades.Empresa;
import com.autobots.automanager.entitades.Mercadoria;
import com.autobots.automanager.entitades.Servico;
import com.autobots.automanager.entitades.Usuario;
import com.autobots.automanager.entitades.Venda;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class AdicionadorLinkEmpresa implements AdicionadorLink<Empresa> {
	@Autowired
	private AdicionadorLinkUsuario linkUsuario;
	@Autowired
	private AdicionadorLinkMercadoria linkMercadoria;
	@Autowired
	private AdicionadorLinkServico linkServico;
	@Autowired
	private AdicionadorLinkVenda linkVenda;

	@Override
	public void adicionarLink(List<Empresa> lista) {
		for (Empresa objeto : lista) {
			if (objeto.getId() != null) {
				objeto.adicionarUnico(linkTo(methodOn(EmpresaControle.class).obterEmpresa(objeto.getId())).withSelfRel());
			}
		}
	}

	@Override
	public void adicionarLink(Empresa objeto) {
		if (objeto.getId() == null) {
			return;
		}
		long id = objeto.getId();
		objeto.adicionarUnico(linkTo(methodOn(EmpresaControle.class).obterEmpresa(id)).withSelfRel());
		objeto.adicionarUnico(linkTo(methodOn(EmpresaControle.class).obterEmpresas()).withRel("empresas"));
		objeto.adicionarUnico(linkTo(methodOn(EmpresaControle.class).cadastrarEmpresa(null)).withRel("cadastrar"));
		objeto.adicionarUnico(linkTo(methodOn(EmpresaControle.class).atualizarEmpresa(null)).withRel("atualizar"));
		objeto.adicionarUnico(linkTo(methodOn(EmpresaControle.class).excluirEmpresa(id)).withRel("excluir"));
		objeto.adicionarUnico(
				linkTo(methodOn(UsuarioControle.class).cadastrarUsuario(id, null)).withRel("cadastrar-usuario"));
		objeto.adicionarUnico(linkTo(methodOn(MercadoriaControle.class).cadastrarMercadoria(id, null, null))
				.withRel("cadastrar-mercadoria"));
		objeto.adicionarUnico(
				linkTo(methodOn(ServicoControle.class).cadastrarServico(id, null)).withRel("cadastrar-servico"));
		objeto.adicionarUnico(
				linkTo(methodOn(VendaControle.class).cadastrarVenda(id, null)).withRel("cadastrar-venda"));
		for (Usuario usuario : objeto.getUsuarios()) {
			linkUsuario.adicionarSelf(usuario);
		}
		for (Mercadoria mercadoria : objeto.getMercadorias()) {
			linkMercadoria.adicionarSelf(mercadoria);
		}
		for (Servico servico : objeto.getServicos()) {
			linkServico.adicionarSelf(servico);
		}
		for (Venda venda : objeto.getVendas()) {
			linkVenda.adicionarSelf(venda);
		}
	}
}
