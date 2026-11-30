package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/** Componente concreto do Decorator: o valor cobrado pelo plano, sem nenhum acréscimo. */
public record ValorDoPlano(BigDecimal valor) implements CalculoCobranca {
    public ValorDoPlano {
        valor = Objects.requireNonNull(valor).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal valorEm(LocalDate data) {
        return valor;
    }
}
