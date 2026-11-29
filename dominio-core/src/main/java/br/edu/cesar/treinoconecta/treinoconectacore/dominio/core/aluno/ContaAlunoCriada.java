package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno;

import java.time.Instant;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;

public record ContaAlunoCriada(AlunoIdentificador aluno, String usuario, Instant ocorrencia) implements EventoDominio {
    public ContaAlunoCriada {
        Objects.requireNonNull(aluno);
        Objects.requireNonNull(usuario);
        Objects.requireNonNull(ocorrencia);
    }
}
