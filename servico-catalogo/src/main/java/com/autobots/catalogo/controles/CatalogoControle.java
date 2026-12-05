package com.autobots.catalogo.controles;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.catalogo.integracao.AutomanagerCliente;
import com.autobots.catalogo.modelos.JsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

// Serviços e mercadorias disponíveis para venda por empresa. Serviço: todos os cadastrados.
// Mercadoria: só as com quantidade em estoque maior que zero.
// Só administrador e gerente consultam (diretores dos grupos). Um vendedor ou cliente recebe 403.
@RestController
public class CatalogoControle {
	@Autowired
	private AutomanagerCliente automanager;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresa/{empresaId}/catalogo")
	public ResponseEntity<ObjectNode> daEmpresa(@PathVariable long empresaId) {
		return ResponseEntity.ok(resumo(automanager.obterEmpresa(empresaId)));
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresas/catalogo")
	public ResponseEntity<List<ObjectNode>> deTodasAsEmpresas() {
		List<ObjectNode> resposta = new ArrayList<>();
		for (JsonNode empresa : automanager.obterEmpresas()) {
			resposta.add(resumo(empresa));
		}
		return ResponseEntity.ok(resposta);
	}

	private ObjectNode resumo(JsonNode empresa) {
		ObjectNode resumo = JsonUtil.cabecalhoEmpresa(empresa);
		ArrayNode servicos = JsonUtil.novoObjeto().arrayNode();
		for (JsonNode servico : JsonUtil.ordenadoPorId(empresa.path("servicos"))) {
			servicos.add(JsonUtil.limpar(servico));
		}
		ArrayNode mercadorias = JsonUtil.novoObjeto().arrayNode();
		for (JsonNode mercadoria : JsonUtil.ordenadoPorId(empresa.path("mercadorias"))) {
			if (mercadoria.path("quantidade").asLong() > 0) {
				mercadorias.add(JsonUtil.limpar(mercadoria));
			}
		}
		resumo.put("quantidadeServicos", servicos.size());
		resumo.put("quantidadeMercadorias", mercadorias.size());
		resumo.set("servicos", servicos);
		resumo.set("mercadorias", mercadorias);
		return resumo;
	}
}
