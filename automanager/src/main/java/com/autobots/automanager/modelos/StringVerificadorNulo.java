package com.autobots.automanager.modelos;

public class StringVerificadorNulo {

	// devolve true quando o texto é nulo ou vazio (ou seja, não deve ser usado na atualização)
	public boolean verificar(String dado) {
		return dado == null || dado.isBlank();
	}
}
