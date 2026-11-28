package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;

public record GrupoTreinoEncerrado(GrupoTreinoIdentificador grupo, AlunoIdentificador organizador, Instant ocorrencia)
        implements EventoDominio {
    public GrupoTreinoEncerrado {
        Objects.requireNonNull(grupo);
        Objects.requireNonNull(organizador);
        Objects.requireNonNull(ocorrencia);
    }
}
