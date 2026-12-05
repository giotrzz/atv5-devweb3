package com.autobots.funcionarios.modelos;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

// Funções de apoio para montar as respostas a partir do JSON do automanager.
public final class JsonUtil {
	private static final ObjectMapper MAPPER = new ObjectMapper();
	// credenciais (nome de usuário, hash da senha, código de barras) nunca saem daqui; links HATEOAS
	// apontariam para o endereço interno do automanager
	private static final List<String> CAMPOS_REMOVIDOS = Arrays.asList("credenciais", "_links", "links");

	private JsonUtil() {
	}

	public static ObjectNode novoObjeto() {
		return MAPPER.createObjectNode();
	}

	// remove, em qualquer nível, os campos que não podem ser expostos. Devolve o próprio nó.
	public static JsonNode limpar(JsonNode no) {
		if (no.isObject()) {
			ObjectNode objeto = (ObjectNode) no;
			objeto.remove(CAMPOS_REMOVIDOS);
			objeto.elements().forEachRemaining(JsonUtil::limpar);
		} else if (no.isArray()) {
			for (JsonNode filho : no) {
				limpar(filho);
			}
		}
		return no;
	}

	// os conjuntos do automanager (Set) chegam em ordem qualquer: ordena por id para a resposta ser estável
	public static List<JsonNode> ordenadoPorId(JsonNode lista) {
		List<JsonNode> itens = new ArrayList<>();
		for (JsonNode item : lista) {
			itens.add(item);
		}
		itens.sort(Comparator.comparingLong(item -> item.path("id").asLong()));
		return itens;
	}

	// true se o usuário (JSON) tem pelo menos um dos perfis informados
	public static boolean temPerfil(JsonNode usuario, String... perfis) {
		Set<String> procurados = new HashSet<>(Arrays.asList(perfis));
		for (JsonNode perfil : usuario.path("perfis")) {
			if (procurados.contains(perfil.asText())) {
				return true;
			}
		}
		return false;
	}

	// início padrão de toda resposta: identifica a empresa (loja)
	public static ObjectNode cabecalhoEmpresa(JsonNode empresa) {
		ObjectNode cabecalho = novoObjeto();
		cabecalho.put("empresaId", empresa.path("id").asLong());
		cabecalho.set("razaoSocial", empresa.get("razaoSocial"));
		cabecalho.set("nomeFantasia", empresa.get("nomeFantasia"));
		return cabecalho;
	}

	public static double arredondar(double valor) {
		return Math.round(valor * 100.0) / 100.0;
	}
}
