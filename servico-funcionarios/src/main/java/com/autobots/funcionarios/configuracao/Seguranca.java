package com.autobots.funcionarios.configuracao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.autobots.funcionarios.filtros.Autorizador;
import com.autobots.funcionarios.jwt.ServicoJwt;

// Toda rota exige token JWT emitido pelo automanager (POST /login lá). Este serviço não tem login próprio.
// O perfil vem da claim "perfis" do token e é conferido por @PreAuthorize nos controllers.
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true)
public class Seguranca extends WebSecurityConfigurerAdapter {
	@Autowired
	private ServicoJwt servicoJwt;

	@Override
	protected void configure(HttpSecurity http) throws Exception {
		http.csrf().disable();
		http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
		http.authorizeRequests()
				// /error precisa ser liberada, senão o Spring responde 401 no lugar do status real (404, 400...)
				.antMatchers("/error").permitAll()
				.anyRequest().authenticated();
		// sem token ou token inválido: 401 (token válido sem permissão: 403, via @PreAuthorize)
		http.exceptionHandling().authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED));
		http.addFilterBefore(new Autorizador(servicoJwt), UsernamePasswordAuthenticationFilter.class);
	}
}
