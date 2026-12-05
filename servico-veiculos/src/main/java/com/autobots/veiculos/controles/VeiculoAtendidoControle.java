package com.autobots.veiculos.controles;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.veiculos.integracao.AutomanagerCliente;
import com.autobots.veiculos.modelos.JsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

// Veículos atendidos por empresa: os veículos que aparecem em pelo menos uma venda da empresa.
// Cada veículo vem uma vez, com o cliente dono e quantas vezes foi atendido.
// Só administrador e gerente consultam (diretores dos grupos). Um vendedor ou cliente recebe 403.
@RestController
public class VeiculoAtendidoControle {
	@Autowired
	private AutomanagerCliente automanager;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresa/{empresaId}/veiculos")
	public ResponseEntity<ObjectNode> daEmpresa(@PathVariable long empresaId) {
		return ResponseEntity.ok(resumo(automanager.obterEmpresa(empresaId)));
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresas/veiculos")
	public ResponseEntity<List<ObjectNode>> deTodasAsEmpresas() {
		List<ObjectNode> resposta = new ArrayList<>();
		for (JsonNode empresa : automanager.obterEmpresas()) {
			resposta.add(resumo(empresa));
		}
		return ResponseEntity.ok(resposta);
	}

	private ObjectNode resumo(JsonNode empresa) {
		Map<Long, ObjectNode> veiculos = new LinkedHashMap<>();
		for (JsonNode venda : JsonUtil.ordenadoPorId(empresa.path("vendas"))) {
			JsonNode veiculo = venda.get("veiculo");
			if (veiculo == null || veiculo.isNull()) {
				continue;
			}
			long id = veiculo.path("id").asLong();
			ObjectNode linha = veiculos.get(id);
			if (linha == null) {
				JsonNode copia = veiculo.deepCopy();
				linha = (ObjectNode) JsonUtil.limpar(copia);
				JsonNode cliente = venda.path("cliente");
				ObjectNode dono = JsonUtil.novoObjeto();
				dono.set("id", cliente.get("id"));
				dono.set("nome", cliente.get("nome"));
				dono.set("nomeSocial", cliente.get("nomeSocial"));
				linha.set("cliente", dono);
				linha.put("atendimentos", 0);
				veiculos.put(id, linha);
			}
			linha.put("atendimentos", linha.path("atendimentos").asInt() + 1);
		}

		ObjectNode resumo = JsonUtil.cabecalhoEmpresa(empresa);
		ArrayNode lista = JsonUtil.novoObjeto().arrayNode();
		for (ObjectNode linha : veiculos.values()) {
			lista.add(linha);
		}
		resumo.put("quantidade", lista.size());
		resumo.set("veiculos", lista);
		return resumo;
	}
}
