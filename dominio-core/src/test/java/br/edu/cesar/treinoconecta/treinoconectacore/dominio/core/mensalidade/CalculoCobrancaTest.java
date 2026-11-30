package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.AdesaoPlanoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;

/** Decorator (João Pedro): cada acréscimo embrulha o cálculo anterior e soma a sua parte. */
class CalculoCobrancaTest {
    private static final BigDecimal CEM_REAIS = new BigDecimal("100.00");
    private static final LocalDate VENCIMENTO = LocalDate.parse("2026-11-06");

    @Test
    void valorDoPlanoSozinhoNaoTemAcrescimo() {
        assertEquals(CEM_REAIS, new ValorDoPlano(new BigDecimal("100")).valorEm(VENCIMENTO.plusDays(10)));
    }

    @Test
    void decoradoresSomamMultaEJurosSobreOValorOriginal() {
        CalculoCobranca calculo = new ValorDoPlano(CEM_REAIS);
        calculo = new MultaPorAtraso(calculo, CEM_REAIS, VENCIMENTO);
        calculo = new JurosPorAtraso(calculo, CEM_REAIS, VENCIMENTO);

        // 15 dias de atraso: multa de 2% (2,00) e juros de 1% ao mês proporcionais (0,50).
        assertEquals(new BigDecimal("102.50"), calculo.valorEm(VENCIMENTO.plusDays(15)));
        // Até o vencimento os decoradores não acrescentam nada.
        assertEquals(CEM_REAIS, calculo.valorEm(VENCIMENTO));
    }

    @Test
    void aOrdemDosDecoradoresNaoMudaOTotal() {
        CalculoCobranca jurosPrimeiro = new MultaPorAtraso(new JurosPorAtraso(new ValorDoPlano(CEM_REAIS), CEM_REAIS,
                VENCIMENTO), CEM_REAIS, VENCIMENTO);
        assertEquals(new BigDecimal("102.50"), jurosPrimeiro.valorEm(VENCIMENTO.plusDays(15)));
    }

    @Test
    void mensalidadeMontaAPilhaSoQuandoEstaAtrasada() {
        var periodo = new PeriodoCobranca(LocalDate.parse("2026-11-01"), LocalDate.parse("2026-11-30"));
        var mensalidade = new Mensalidade(Optional.empty(), new AdesaoPlanoIdentificador("1"),
                new AlunoIdentificador("1"), periodo, VENCIMENTO, CEM_REAIS, SituacaoMensalidade.ABERTA, List.of());

        assertInstanceOf(ValorDoPlano.class, mensalidade.calculoDeCobranca(VENCIMENTO));
        assertInstanceOf(JurosPorAtraso.class, mensalidade.calculoDeCobranca(VENCIMENTO.plusDays(1)));
        assertEquals(new BigDecimal("102.50"), mensalidade.valorDevidoEm(VENCIMENTO.plusDays(15)));
        assertEquals(new BigDecimal("2.00"), mensalidade.multaEm(VENCIMENTO.plusDays(15)));
        assertEquals(new BigDecimal("0.50"), mensalidade.jurosEm(VENCIMENTO.plusDays(15)));
    }
}
