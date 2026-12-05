package com.autobots.clientes.controles;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.clientes.integracao.AutomanagerCliente;
import com.autobots.clientes.modelos.JsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

// clientes por empresa, com informações completas
// Só administrador e gerente consultam (diretores dos grupos). Um vendedor ou cliente recebe 403.
@RestController
public class ClienteControle {
	private static final String[] PERFIS = { "CLIENTE" };

	@Autowired
	private AutomanagerCliente automanager;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresa/{empresaId}/clientes")
	public ResponseEntity<ObjectNode> daEmpresa(@PathVariable long empresaId) {
		return ResponseEntity.ok(resumo(automanager.obterEmpresa(empresaId)));
	}

	// visão geral: uma entrada por empresa (loja) cadastrada
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresas/clientes")
	public ResponseEntity<List<ObjectNode>> deTodasAsEmpresas() {
		List<ObjectNode> resposta = new ArrayList<>();
		for (JsonNode empresa : automanager.obterEmpresas()) {
			resposta.add(resumo(empresa));
		}
		return ResponseEntity.ok(resposta);
	}

	private ObjectNode resumo(JsonNode empresa) {
		ObjectNode resumo = JsonUtil.cabecalhoEmpresa(empresa);
		ArrayNode lista = JsonUtil.novoObjeto().arrayNode();
		for (JsonNode usuario : JsonUtil.ordenadoPorId(empresa.path("usuarios"))) {
			if (JsonUtil.temPerfil(usuario, PERFIS)) {
				lista.add(JsonUtil.limpar(usuario));
			}
		}
		resumo.put("quantidade", lista.size());
		resumo.set("clientes", lista);
		return resumo;
	}
}
