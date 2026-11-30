package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Decorador concreto: multa única, aplicada assim que a mensalidade vence. */
public final class MultaPorAtraso extends AcrescimoPorAtraso {

    public MultaPorAtraso(CalculoCobranca embrulhado, BigDecimal valorOriginal, LocalDate vencimento) {
        super(embrulhado, valorOriginal, vencimento);
    }

    @Override
    protected BigDecimal calcular(BigDecimal valorOriginal, long diasDeAtraso) {
        return valorOriginal.multiply(ParametrosFinanceiros.PERCENTUAL_MULTA).divide(CEM, 2, RoundingMode.HALF_UP);
    }
}
