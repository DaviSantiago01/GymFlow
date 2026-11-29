package br.edu.cesar.treinoconecta.treinoconectacore.dominio;

import java.time.Instant;

/** Fato relevante para o negócio que já aconteceu dentro de um agregado. */
public interface EventoDominio {
	Instant ocorrencia();
}
