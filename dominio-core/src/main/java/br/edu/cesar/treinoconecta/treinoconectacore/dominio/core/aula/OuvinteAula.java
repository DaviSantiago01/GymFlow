package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import java.time.OffsetDateTime;

/**
 * Padrão Observer: observador.
 * <p>
 * Quem precisa reagir quando a academia cancela uma aula (F013, RN005) implementa esta interface e se registra no
 * {@link AulaServico}. O serviço não sabe o que cada ouvinte faz, só avisa todos depois de gravar o cancelamento.
 */
@FunctionalInterface
public interface OuvinteAula {
    void aulaCancelada(AulaIdentificador identificador, Aula aula, OffsetDateTime instante);
}
