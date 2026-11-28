package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor;

import java.time.Instant;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.TreinoIdentificador;

/** Usado para atualizar as médias do perfil do professor. */
public record AvaliacaoProfessorRegistrada(AvaliacaoProfessorIdentificador avaliacao, ProfessorIdentificador professor,
        TreinoIdentificador treino, NotasAvaliacao notas, Instant ocorrencia) implements EventoDominio {
    public AvaliacaoProfessorRegistrada {
        Objects.requireNonNull(avaliacao);
        Objects.requireNonNull(professor);
        Objects.requireNonNull(treino);
        Objects.requireNonNull(notas);
        Objects.requireNonNull(ocorrencia);
    }
}
