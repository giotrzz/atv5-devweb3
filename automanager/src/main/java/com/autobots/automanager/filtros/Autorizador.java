package com.autobots.automanager.filtros;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import com.autobots.automanager.jwt.ServicoJwt;

// Roda em toda requisição: se vier "Authorization: Bearer <token>" válido, autentica o usuário
// com os perfis atuais dele. Sem token (ou com token ruim) a requisição segue sem autenticação
// e a configuração de segurança responde 401.
public class Autorizador extends BasicAuthenticationFilter {
	private final ServicoJwt servicoJwt;
	private final UserDetailsService servicoUsuario;

	public Autorizador(AuthenticationManager gerenciador, ServicoJwt servicoJwt, UserDetailsService servicoUsuario) {
		super(gerenciador);
		this.servicoJwt = servicoJwt;
		this.servicoUsuario = servicoUsuario;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws IOException, ServletException {
		String cabecalho = request.getHeader("Authorization");
		if (cabecalho != null && cabecalho.startsWith("Bearer ")) {
			String nomeUsuario = servicoJwt.obterNomeUsuario(cabecalho.substring(7));
			if (nomeUsuario != null) {
				try {
					UserDetails detalhes = servicoUsuario.loadUserByUsername(nomeUsuario);
					if (detalhes.isEnabled()) {
						SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
								detalhes, null, detalhes.getAuthorities()));
					}
				} catch (UsernameNotFoundException e) {
					// usuário apagado depois de emitido o token: segue sem autenticação
				}
			}
		}
		chain.doFilter(request, response);
	}
}
