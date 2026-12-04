package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import java.time.Instant;
import org.apache.commons.lang3.Validate;

/**
 * Padrão State (F001).
 * <p>
 * Cada situação da reserva é um estado que sabe quais transições aceita. Só a reserva {@link #ATIVA} pode ser
 * cancelada, encerrada (liberada) ou vencer; {@link #CANCELADA}, {@link #ENCERRADA} e {@link #VENCIDA} são finais e
 * recusam o cancelamento e a liberação. A {@link ReservaArmario} é o contexto: ela confere quem pede a transição e
 * delega o resto à situação atual, em vez de comparar a situação em cada operação.
 */
public enum SituacaoReserva {
    ATIVA {
        @Override boolean ativaEm(ReservaArmario reserva, Instant agora) {
            return agora.isBefore(reserva.getTermino());
        }
        @Override ReservaArmario cancelar(ReservaArmario reserva, Instant agora) {
            exigirEmAndamento(reserva, agora);
            return reserva.finalizar(CANCELADA, agora);
        }
        @Override ReservaArmario encerrar(ReservaArmario reserva, Instant agora) {
            exigirEmAndamento(reserva, agora);
            Validate.validState(!agora.isBefore(reserva.getInicio()), USO_NAO_COMECOU);
            return reserva.finalizar(ENCERRADA, agora);
        }
        @Override ReservaArmario vencer(ReservaArmario reserva, Instant agora) {
            return agora.isBefore(reserva.getTermino()) ? reserva : reserva.finalizar(VENCIDA, reserva.getTermino());
        }
        private void exigirEmAndamento(ReservaArmario reserva, Instant agora) {
            Validate.validState(ativaEm(reserva, agora), JA_FINALIZADA);
            Validate.validState(!agora.isBefore(reserva.getConfirmacao()), "Horário anterior à confirmação");
        }
    },
    CANCELADA,
    ENCERRADA,
    VENCIDA;

    public static final String JA_FINALIZADA = "A reserva já foi finalizada";
    public static final String USO_NAO_COMECOU = "O uso do armário ainda não começou; você pode cancelar a reserva";

    /** Os estados finais nunca estão ativos. */
    boolean ativaEm(ReservaArmario reserva, Instant agora) {
        return false;
    }

    /** Os estados finais recusam o cancelamento. */
    ReservaArmario cancelar(ReservaArmario reserva, Instant agora) {
        throw new IllegalStateException(JA_FINALIZADA);
    }

    /** Os estados finais recusam a liberação. */
    ReservaArmario encerrar(ReservaArmario reserva, Instant agora) {
        throw new IllegalStateException(JA_FINALIZADA);
    }

    /** Uma reserva já finalizada não vence de novo. */
    ReservaArmario vencer(ReservaArmario reserva, Instant agora) {
        return reserva;
    }
}
