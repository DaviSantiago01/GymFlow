package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.function.BiConsumer;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.Aula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.OuvinteAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.spi.IGrupoTreinoRepositorio;

/**
 * Observador das aulas (padrão Observer do {@link br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaServico}):
 * mantém os treinos de grupo coerentes com as vagas que eles ocupam. Se a academia cancela a aula, os treinos futuros
 * marcados nela são cancelados; se a inscrição de um aluno é cancelada pela grade, a presença confirmada dele no treino
 * também é cancelada.
 */
public final class SincronizacaoTreinosGrupo implements OuvinteAula {
    private final IGrupoTreinoRepositorio grupos;

    public SincronizacaoTreinosGrupo(IGrupoTreinoRepositorio grupos) {
        this.grupos = Objects.requireNonNull(grupos);
    }

    @Override
    public void aulaCancelada(AulaIdentificador identificador, Aula aula, OffsetDateTime instante) {
        atualizar(identificador, (g, id) -> g.aulaCancelada(id, instante.toInstant()));
    }

    @Override
    public void inscricaoCancelada(AulaIdentificador aula, AlunoIdentificador aluno, OffsetDateTime instante) {
        atualizar(aula, (g, id) -> g.inscricaoCancelada(id, aluno, instante.toInstant()));
    }

    private void atualizar(AulaIdentificador aula, BiConsumer<GrupoTreino, AulaIdentificador> acao) {
        for (var id : grupos.comTreinoNaAula(aula)) {
            var grupo = grupos.bloquear(id);
            acao.accept(grupo, aula);
            grupos.alterar(grupo);
        }
    }
}
