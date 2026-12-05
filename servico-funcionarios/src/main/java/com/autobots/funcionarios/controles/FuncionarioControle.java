package com.autobots.funcionarios.controles;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.funcionarios.integracao.AutomanagerCliente;
import com.autobots.funcionarios.modelos.JsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

// funcionários (administrador, gerente e vendedor) por empresa, com informações completas
// Só administrador e gerente consultam (diretores dos grupos). Um vendedor ou cliente recebe 403.
@RestController
public class FuncionarioControle {
	private static final String[] PERFIS = { "ADMINISTRADOR", "GERENTE", "VENDEDOR" };

	@Autowired
	private AutomanagerCliente automanager;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresa/{empresaId}/funcionarios")
	public ResponseEntity<ObjectNode> daEmpresa(@PathVariable long empresaId) {
		return ResponseEntity.ok(resumo(automanager.obterEmpresa(empresaId)));
	}

	// visão geral: uma entrada por empresa (loja) cadastrada
	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresas/funcionarios")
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
		resumo.set("funcionarios", lista);
		return resumo;
	}
}
