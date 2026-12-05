package com.autobots.funcionarios.integracao;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.JsonNode;

// Comunicação entre micro-serviços: consulta o automanager repassando o token JWT de quem chamou.
// Os dados voltam como JsonNode para este serviço não depender das entidades do automanager.
// Se o automanager recusar (401, 403, 404), o mesmo status é devolvido a quem chamou este serviço.
@Component
public class AutomanagerCliente {
	private final RestTemplate restTemplate;
	private final String url;

	public AutomanagerCliente(RestTemplateBuilder construtor, @Value("${automanager.url}") String url) {
		this.restTemplate = construtor
				.setConnectTimeout(Duration.ofSeconds(5))
				.setReadTimeout(Duration.ofSeconds(15))
				.build();
		this.url = url;
	}

	public JsonNode obterEmpresa(long id) {
		return consultar("/empresa/" + id);
	}

	// o automanager responde 404 quando não há nenhuma empresa: aqui vira lista vazia
	public List<JsonNode> obterEmpresas() {
		List<JsonNode> empresas = new ArrayList<>();
		try {
			consultar("/empresas").forEach(empresas::add);
		} catch (ResponseStatusException e) {
			if (e.getStatus() != HttpStatus.NOT_FOUND) {
				throw e;
			}
		}
		return empresas;
	}

	private JsonNode consultar(String caminho) {
		Authentication autenticacao = SecurityContextHolder.getContext().getAuthentication();
		if (autenticacao == null || !(autenticacao.getCredentials() instanceof String)) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token ausente");
		}
		HttpHeaders cabecalhos = new HttpHeaders();
		cabecalhos.setBearerAuth((String) autenticacao.getCredentials());
		cabecalhos.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
		try {
			JsonNode corpo = restTemplate
					.exchange(url + caminho, HttpMethod.GET, new HttpEntity<>(cabecalhos), JsonNode.class)
					.getBody();
			if (corpo == null) {
				throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Resposta vazia do automanager");
			}
			return corpo;
		} catch (HttpStatusCodeException e) {
			throw new ResponseStatusException(e.getStatusCode(), "automanager respondeu " + e.getRawStatusCode());
		} catch (ResourceAccessException e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "automanager indisponível");
		}
	}
}
