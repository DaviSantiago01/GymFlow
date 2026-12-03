package br.edu.cesar.treinoconecta.treinoconectacore.ui.backend.core.armario;

import java.time.LocalDate;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
/** Faixas de horário e duração são validadas pelo domínio (RN003), que explica o motivo da recusa. */
public record ReservaRequisicao(@NotNull LocalDate data,
        @NotNull @Digits(integer=2, fraction=0) BigDecimal hora,
        @NotNull @Digits(integer=1, fraction=0) BigDecimal duracaoHoras) { }
