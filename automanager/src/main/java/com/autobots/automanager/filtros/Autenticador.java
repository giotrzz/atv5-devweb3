package com.autobots.automanager.filtros;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.autobots.automanager.jwt.ServicoJwt;
import com.autobots.automanager.modelos.LoginRequisicao;
import com.fasterxml.jackson.databind.ObjectMapper;

// Trata o POST /login: confere nome de usuário e senha e devolve o token JWT.
// O token vai no cabeçalho "Authorization: Bearer ..." da resposta e também no corpo, como {"token": "..."}.
public class Autenticador extends UsernamePasswordAuthenticationFilter {
	private final ServicoJwt servicoJwt;

	public Autenticador(AuthenticationManager gerenciador, ServicoJwt servicoJwt) {
		this.servicoJwt = servicoJwt;
		setAuthenticationManager(gerenciador);
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
			throws AuthenticationException {
		try {
			LoginRequisicao login = new ObjectMapper().readValue(request.getInputStream(), LoginRequisicao.class);
			return getAuthenticationManager().authenticate(
					new UsernamePasswordAuthenticationToken(login.getNomeUsuario(), login.getSenha()));
		} catch (IOException e) {
			throw new AuthenticationServiceException("Corpo da requisição de login inválido", e);
		}
	}

	@Override
	protected void successfulAuthentication(HttpServletRequest request, HttpServletResponse response,
			FilterChain chain, Authentication autenticacao) throws IOException, ServletException {
		UserDetails detalhes = (UserDetails) autenticacao.getPrincipal();
		// perfis (sem o prefixo ROLE_) vão dentro do token para os micro-serviços da atividade 5
		List<String> perfis = detalhes.getAuthorities().stream()
				.map(autoridade -> autoridade.getAuthority().replaceFirst("^ROLE_", ""))
				.collect(Collectors.toList());
		String token = servicoJwt.gerar(detalhes.getUsername(), perfis);
		response.addHeader("Authorization", "Bearer " + token);
		response.setStatus(HttpServletResponse.SC_OK);
		response.setContentType("application/json");
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write("{\"token\":\"" + token + "\"}");
	}
}
