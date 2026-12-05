package com.autobots.automanager.modelos;

import java.util.HashSet;
import java.util.Set;

import lombok.Getter;
import lombok.Setter;

// Corpo das requisições de venda: referencia cliente, funcionário, veículo, mercadorias e serviços pelos ids
@Getter
@Setter
public class VendaRequisicao {
	private String identificacao;
	private Long clienteId;
	private Long funcionarioId;
	private Long veiculoId;
	private Set<Long> mercadoriasIds = new HashSet<>();
	private Set<Long> servicosIds = new HashSet<>();
}
