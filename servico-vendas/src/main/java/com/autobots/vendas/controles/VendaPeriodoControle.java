package com.autobots.vendas.controles;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.autobots.vendas.integracao.AutomanagerCliente;
import com.autobots.vendas.modelos.JsonUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

// Serviços e peças vendidos por empresa em um período (datas no formato yyyy-MM-dd, inclusive nas duas pontas,
// fuso America/Sao_Paulo). Devolve cada venda, os totais e a lista agregada do que foi vendido.
// Só administrador e gerente consultam (diretores dos grupos). Um vendedor ou cliente recebe 403.
@RestController
public class VendaPeriodoControle {
	private static final ZoneId ZONA = ZoneId.of("America/Sao_Paulo");

	@Autowired
	private AutomanagerCliente automanager;

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresa/{empresaId}/vendas")
	public ResponseEntity<ObjectNode> daEmpresa(@PathVariable long empresaId,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		validarPeriodo(inicio, fim);
		return ResponseEntity.ok(resumo(automanager.obterEmpresa(empresaId), inicio, fim));
	}

	@PreAuthorize("hasAnyRole('ADMINISTRADOR','GERENTE')")
	@GetMapping("/empresas/vendas")
	public ResponseEntity<List<ObjectNode>> deTodasAsEmpresas(
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
			@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fim) {
		validarPeriodo(inicio, fim);
		List<ObjectNode> resposta = new ArrayList<>();
		for (JsonNode empresa : automanager.obterEmpresas()) {
			resposta.add(resumo(empresa, inicio, fim));
		}
		return ResponseEntity.ok(resposta);
	}

	private void validarPeriodo(LocalDate inicio, LocalDate fim) {
		if (inicio.isAfter(fim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data de início não pode ser depois da data de fim");
		}
	}

	private ObjectNode resumo(JsonNode empresa, LocalDate inicio, LocalDate fim) {
		ObjectNode resumo = JsonUtil.cabecalhoEmpresa(empresa);
		resumo.put("inicio", inicio.toString());
		resumo.put("fim", fim.toString());

		ArrayNode vendas = JsonUtil.novoObjeto().arrayNode();
		Map<Long, ObjectNode> servicosVendidos = new LinkedHashMap<>();
		Map<Long, ObjectNode> mercadoriasVendidas = new LinkedHashMap<>();
		double totalPeriodo = 0;

		for (JsonNode venda : JsonUtil.ordenadoPorId(empresa.path("vendas"))) {
			LocalDate data = dataDaVenda(venda);
			if (data == null || data.isBefore(inicio) || data.isAfter(fim)) {
				continue;
			}
			ObjectNode copia = (ObjectNode) JsonUtil.limpar(venda);
			double totalVenda = 0;
			for (JsonNode servico : copia.path("servicos")) {
				totalVenda += servico.path("valor").asDouble();
				acumular(servicosVendidos, servico);
			}
			for (JsonNode mercadoria : copia.path("mercadorias")) {
				totalVenda += mercadoria.path("valor").asDouble();
				acumular(mercadoriasVendidas, mercadoria);
			}
			copia.put("valorTotal", JsonUtil.arredondar(totalVenda));
			vendas.add(copia);
			totalPeriodo += totalVenda;
		}

		resumo.put("quantidadeVendas", vendas.size());
		resumo.put("valorTotal", JsonUtil.arredondar(totalPeriodo));
		resumo.set("servicosVendidos", comoLista(servicosVendidos));
		resumo.set("mercadoriasVendidas", comoLista(mercadoriasVendidas));
		resumo.set("vendas", vendas);
		return resumo;
	}

	// soma o item (serviço ou mercadoria) na lista agregada: quantas vezes foi vendido e quanto rendeu
	private void acumular(Map<Long, ObjectNode> agregado, JsonNode item) {
		long id = item.path("id").asLong();
		ObjectNode linha = agregado.get(id);
		if (linha == null) {
			linha = JsonUtil.novoObjeto();
			linha.put("id", id);
			linha.set("nome", item.get("nome"));
			linha.put("valorUnitario", item.path("valor").asDouble());
			linha.put("quantidadeVendida", 0);
			linha.put("valorTotal", 0.0);
			agregado.put(id, linha);
		}
		linha.put("quantidadeVendida", linha.path("quantidadeVendida").asInt() + 1);
		linha.put("valorTotal", JsonUtil.arredondar(linha.path("valorTotal").asDouble() + item.path("valor").asDouble()));
	}

	private ArrayNode comoLista(Map<Long, ObjectNode> agregado) {
		ArrayNode lista = JsonUtil.novoObjeto().arrayNode();
		for (ObjectNode linha : agregado.values()) {
			lista.add(linha);
		}
		return lista;
	}

	// o automanager devolve a data de cadastro em ISO-8601 (ou em milissegundos, conforme a configuração do Jackson)
	private LocalDate dataDaVenda(JsonNode venda) {
		JsonNode cadastro = venda.get("cadastro");
		if (cadastro == null || cadastro.isNull()) {
			return null;
		}
		if (cadastro.isNumber()) {
			return Instant.ofEpochMilli(cadastro.asLong()).atZone(ZONA).toLocalDate();
		}
		try {
			return ZonedDateTime.parse(cadastro.asText(), DateTimeFormatter.ISO_DATE_TIME)
					.withZoneSameInstant(ZONA).toLocalDate();
		} catch (DateTimeParseException e) {
			return null;
		}
	}
}
