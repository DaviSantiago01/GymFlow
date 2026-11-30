package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;

/** Cada convidado recebe um convite de treino com o prazo de confirmação. */
public record TreinoGrupoProposto(GrupoTreinoIdentificador grupo, AulaIdentificador aula, Instant inicio, Especialidade modalidade,
        ProfissionalIdentificador professor, Instant prazo, List<AlunoIdentificador> convidados, Instant ocorrencia)
        implements EventoDominio {
    public TreinoGrupoProposto {
        Objects.requireNonNull(grupo);
        Objects.requireNonNull(aula);
        Objects.requireNonNull(inicio);
        Objects.requireNonNull(modalidade);
        Objects.requireNonNull(professor);
        Objects.requireNonNull(prazo);
        convidados = List.copyOf(convidados);
        Objects.requireNonNull(ocorrencia);
    }
}
