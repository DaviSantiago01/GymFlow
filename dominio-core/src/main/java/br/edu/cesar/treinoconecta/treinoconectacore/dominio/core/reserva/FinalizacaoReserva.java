package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import java.time.Instant;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;

/**
 * Padrão Strategy.
 * <p>
 * Uma reserva de armário ativa termina de dois jeitos (F001): o aluno cancela antes de usar ou libera o armário depois
 * que o uso começou. O serviço segue o mesmo roteiro nos dois casos (bloqueia, finaliza e grava) e só a forma de
 * finalizar muda. Antes isso era decidido por um parâmetro booleano; agora cada forma é uma estratégia.
 */
@FunctionalInterface
public interface FinalizacaoReserva {

    ReservaArmario finalizar(ReservaArmario reserva, AlunoIdentificador responsavel, Instant agora);

    /** Desistência antes ou durante o período reservado. */
    FinalizacaoReserva CANCELAMENTO = new Cancelamento();

    /** Liberação do armário depois que o uso começou. */
    FinalizacaoReserva LIBERACAO = new Liberacao();

    final class Cancelamento implements FinalizacaoReserva {
        @Override
        public ReservaArmario finalizar(ReservaArmario reserva, AlunoIdentificador responsavel, Instant agora) {
            return reserva.cancelar(responsavel, agora);
        }
    }

    final class Liberacao implements FinalizacaoReserva {
        @Override
        public ReservaArmario finalizar(ReservaArmario reserva, AlunoIdentificador responsavel, Instant agora) {
            return reserva.encerrar(responsavel, agora);
        }
    }
}
