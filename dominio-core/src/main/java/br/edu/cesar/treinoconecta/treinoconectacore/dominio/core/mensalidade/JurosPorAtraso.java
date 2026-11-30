package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Decorador concreto: juros simples ao mês, proporcionais aos dias de atraso. */
public final class JurosPorAtraso extends AcrescimoPorAtraso {

    public JurosPorAtraso(CalculoCobranca embrulhado, BigDecimal valorOriginal, LocalDate vencimento) {
        super(embrulhado, valorOriginal, vencimento);
    }

    @Override
    protected BigDecimal calcular(BigDecimal valorOriginal, long diasDeAtraso) {
        var divisor = CEM.multiply(BigDecimal.valueOf(ParametrosFinanceiros.DIAS_DO_MES_PARA_JUROS));
        return valorOriginal.multiply(ParametrosFinanceiros.PERCENTUAL_JUROS_MENSAL)
                .multiply(BigDecimal.valueOf(diasDeAtraso)).divide(divisor, 2, RoundingMode.HALF_UP);
    }
}
