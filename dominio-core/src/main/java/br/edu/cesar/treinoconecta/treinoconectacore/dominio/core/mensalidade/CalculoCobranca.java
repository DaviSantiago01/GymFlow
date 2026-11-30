package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Padrão Decorator: componente.
 * <p>
 * Tudo que sabe dizer quanto o aluno deve pagar numa data. O valor do plano é o componente concreto; multa e juros são
 * acréscimos que envolvem outro cálculo e somam a sua parte. Assim uma regra nova de cobrança, como um desconto de
 * pontualidade, entra como mais um embrulho sem mexer na mensalidade.
 */
@FunctionalInterface
public interface CalculoCobranca {
    BigDecimal valorEm(LocalDate data);
}
