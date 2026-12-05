package com.autobots.funcionarios.filtros;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.autobots.funcionarios.jwt.ServicoJwt;

import io.jsonwebtoken.Claims;

// Roda em toda requisição: se vier "Authorization: Bearer <token>" válido, autentica o usuário com os
// perfis da claim "perfis". O token fica guardado nas credenciais da autenticação para ser repassado
// ao automanager (que confere o perfil de novo, com os dados atuais do banco).
public class Autorizador extends OncePerRequestFilter {
	private final ServicoJwt servicoJwt;

	public Autorizador(ServicoJwt servicoJwt) {
		this.servicoJwt = servicoJwt;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {
		String cabecalho = request.getHeader("Authorization");
		if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
			String token = cabecalho.substring(7);
			Claims claims = servicoJwt.validar(token);
			if (claims != null && claims.getSubject() != null) {
				List<GrantedAuthority> autoridades = new ArrayList<>();
				Object perfis = claims.get("perfis");
				if (perfis instanceof List) {
					for (Object perfil : (List<?>) perfis) {
						autoridades.add(new SimpleGrantedAuthority("ROLE_" + perfil));
					}
				}
				SecurityContextHolder.getContext().setAuthentication(
						new UsernamePasswordAuthenticationToken(claims.getSubject(), token, autoridades));
			}
		}
		// sem token (ou com token ruim) a requisição segue sem autenticação e a configuração responde 401
		chain.doFilter(request, response);
	}
}
