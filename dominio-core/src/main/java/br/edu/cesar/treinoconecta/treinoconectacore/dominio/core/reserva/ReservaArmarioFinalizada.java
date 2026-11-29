package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import java.time.Instant;
import java.util.Objects;
import org.apache.commons.lang3.Validate;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;

/** O armário voltou a ficar disponível porque a reserva foi cancelada, encerrada ou venceu. */
public record ReservaArmarioFinalizada(ReservaArmarioIdentificador reserva, ArmarioCodigo armario, SituacaoReserva situacao,
        Instant ocorrencia) implements EventoDominio {
    public ReservaArmarioFinalizada {
        Objects.requireNonNull(reserva);
        Objects.requireNonNull(armario);
        Objects.requireNonNull(ocorrencia);
        Validate.isTrue(Objects.requireNonNull(situacao) != SituacaoReserva.ATIVA, "Reserva ainda ativa");
    }

    public static ReservaArmarioFinalizada de(ReservaArmario reserva) {
        return new ReservaArmarioFinalizada(reserva.getIdentificador().orElseThrow(), reserva.getArmario(), reserva.getSituacao(),
                reserva.getEncerramento().orElseThrow());
    }
}
