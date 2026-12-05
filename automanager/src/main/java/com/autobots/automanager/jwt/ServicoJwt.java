package com.autobots.automanager.jwt;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

// Gera e valida os tokens JWT. O token guarda o nome de usuário (subject), a validade e (atividade 5)
// os perfis do usuário na claim "perfis", para que os micro-serviços decidam a autorização sem
// precisar de acesso ao banco. Dentro do automanager os perfis continuam sendo lidos do banco a cada
// requisição, então uma mudança de perfil vale na hora aqui.
@Component
public class ServicoJwt {
	@Value("${jwt.secret}")
	private String segredo;
	@Value("${jwt.expiracao}")
	private long expiracao;

	public String gerar(String nomeUsuario) {
		return gerar(nomeUsuario, new ArrayList<>());
	}

	// perfis sem o prefixo ROLE_ (ex.: ADMINISTRADOR, GERENTE)
	public String gerar(String nomeUsuario, Collection<String> perfis) {
		Date agora = new Date();
		return Jwts.builder()
				.setSubject(nomeUsuario)
				.claim("perfis", new ArrayList<>(perfis))
				.setIssuedAt(agora)
				.setExpiration(new Date(agora.getTime() + expiracao))
				.signWith(SignatureAlgorithm.HS512, segredo.getBytes(StandardCharsets.UTF_8))
				.compact();
	}

	// devolve o nome de usuário do token, ou null se o token for inválido, adulterado ou expirado
	public String obterNomeUsuario(String token) {
		try {
			Claims claims = Jwts.parser()
					.setSigningKey(segredo.getBytes(StandardCharsets.UTF_8))
					.parseClaimsJws(token)
					.getBody();
			return claims.getSubject();
		} catch (JwtException | IllegalArgumentException e) {
			return null;
		}
	}
}
