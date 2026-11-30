package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Decorador base. Guarda o cálculo embrulhado e soma a ele o acréscimo da subclasse. Os percentuais incidem sempre
 * sobre o valor original do plano, e não sobre o total já acrescido, como manda a regra financeira da academia.
 */
public abstract class AcrescimoPorAtraso implements CalculoCobranca {
    protected static final BigDecimal CEM = new BigDecimal("100");

    private final CalculoCobranca embrulhado;
    private final BigDecimal valorOriginal;
    private final LocalDate vencimento;

    protected AcrescimoPorAtraso(CalculoCobranca embrulhado, BigDecimal valorOriginal, LocalDate vencimento) {
        this.embrulhado = Objects.requireNonNull(embrulhado);
        this.valorOriginal = Objects.requireNonNull(valorOriginal);
        this.vencimento = Objects.requireNonNull(vencimento);
    }

    @Override
    public final BigDecimal valorEm(LocalDate data) {
        return embrulhado.valorEm(data).add(acrescimoEm(data));
    }

    /** Somente a parte deste acréscimo, já com duas casas decimais. Zero quando não há atraso. */
    public final BigDecimal acrescimoEm(LocalDate data) {
        Objects.requireNonNull(data);
        long dias = data.isAfter(vencimento) ? ChronoUnit.DAYS.between(vencimento, data) : 0;
        return dias == 0 ? BigDecimal.ZERO.setScale(2) : calcular(valorOriginal, dias);
    }

    protected abstract BigDecimal calcular(BigDecimal valorOriginal, long diasDeAtraso);
}
