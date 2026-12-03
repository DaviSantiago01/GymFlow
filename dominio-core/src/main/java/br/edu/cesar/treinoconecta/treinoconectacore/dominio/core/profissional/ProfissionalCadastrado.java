package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional;

import java.time.Instant;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;

/** Publicado depois que um profissional é cadastrado, para que os contextos que o referenciam se atualizem. */
public record ProfissionalCadastrado(ProfissionalIdentificador profissional, String nome, Instant ocorrencia) implements EventoDominio {
    public ProfissionalCadastrado {
        Objects.requireNonNull(profissional);
        Objects.requireNonNull(nome);
        Objects.requireNonNull(ocorrencia);
    }
}
