package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import java.time.OffsetDateTime;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;

/**
 * Padrão Observer: observador.
 * <p>
 * Quem precisa reagir quando a academia cancela uma aula (F013, RN005) implementa esta interface e se registra no
 * {@link AulaServico}. O serviço não sabe o que cada ouvinte faz, só avisa todos depois de gravar o cancelamento.
 * Os treinos de grupo também escutam o cancelamento de inscrições, porque ocupam vagas das aulas.
 */
@FunctionalInterface
public interface OuvinteAula {
    void aulaCancelada(AulaIdentificador identificador, Aula aula, OffsetDateTime instante);

    /** Avisado depois que uma inscrição do aluno é cancelada pela grade (pelo próprio aluno ou pela gestão). */
    default void inscricaoCancelada(AulaIdentificador aula, AlunoIdentificador aluno, OffsetDateTime instante) {
    }
}
