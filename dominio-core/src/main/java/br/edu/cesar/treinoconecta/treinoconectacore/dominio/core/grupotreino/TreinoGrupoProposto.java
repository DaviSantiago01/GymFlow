package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;

/** Cada convidado recebe um convite de treino com o prazo de confirmação. */
public record TreinoGrupoProposto(GrupoTreinoIdentificador grupo, HorarioTreinoGrupo horario, ProfissionalIdentificador professor,
        Instant prazo, List<AlunoIdentificador> convidados, Instant ocorrencia) implements EventoDominio {
    public TreinoGrupoProposto {
        Objects.requireNonNull(grupo);
        Objects.requireNonNull(horario);
        Objects.requireNonNull(professor);
        Objects.requireNonNull(prazo);
        convidados = List.copyOf(convidados);
        Objects.requireNonNull(ocorrencia);
    }
}
