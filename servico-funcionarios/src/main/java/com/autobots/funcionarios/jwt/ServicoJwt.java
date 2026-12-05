package com.autobots.funcionarios.jwt;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

// Só valida tokens (quem gera é o automanager). Confere assinatura e validade.
@Component
public class ServicoJwt {
	@Value("${jwt.secret}")
	private String segredo;

	// devolve as claims do token, ou null se ele for inválido, adulterado ou expirado
	public Claims validar(String token) {
		try {
			return Jwts.parser()
					.setSigningKey(segredo.getBytes(StandardCharsets.UTF_8))
					.parseClaimsJws(token)
					.getBody();
		} catch (JwtException | IllegalArgumentException e) {
			return null;
		}
	}
}
