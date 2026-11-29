package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import java.time.Instant;
import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;

public record ReservaArmarioConfirmada(ReservaArmarioIdentificador reserva, AlunoIdentificador aluno,
        ArmarioCodigo armario, PeriodoReserva periodo, Instant ocorrencia) implements EventoDominio {
    public ReservaArmarioConfirmada {
        Objects.requireNonNull(reserva);
        Objects.requireNonNull(aluno);
        Objects.requireNonNull(armario);
        Objects.requireNonNull(periodo);
        Objects.requireNonNull(ocorrencia);
    }

    public static ReservaArmarioConfirmada de(ReservaArmario reserva) {
        return new ReservaArmarioConfirmada(reserva.getIdentificador().orElseThrow(), reserva.getAluno(), reserva.getArmario(),
                new PeriodoReserva(reserva.getInicio(), reserva.getTermino()), reserva.getConfirmacao());
    }
}
