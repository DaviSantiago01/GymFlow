package br.edu.cesar.treinoconecta.treinoconectacore.dominio.spi;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;

/** Os serviços de domínio publicam os eventos depois de gravar o agregado; a infraestrutura decide quem os recebe. */
@FunctionalInterface
public interface IEventoDominioPublicador {
	void publicar(EventoDominio evento);
}
