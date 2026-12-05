package com.autobots.automanager.entitades;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;

// Base de todas as entidades com HATEOAS.
// equals/hashCode por identidade: o equals padrão do RepresentationModel compara apenas os links,
// o que faria dois objetos novos (sem links) parecerem iguais e serem descartados dentro de um Set.
public abstract class EntidadeLink<T extends RepresentationModel<? extends T>> extends RepresentationModel<T> {

	@Override
	public boolean equals(Object obj) {
		return this == obj;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(this);
	}

	// evita link repetido quando o mesmo objeto aparece em mais de um lugar da resposta
	public void adicionarUnico(Link link) {
		if (!getLinks().contains(link)) {
			add(link);
		}
	}
}
