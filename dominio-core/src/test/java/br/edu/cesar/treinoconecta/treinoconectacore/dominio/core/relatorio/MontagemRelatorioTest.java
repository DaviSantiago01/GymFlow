package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

/**
 * Strategy (Ivan): cada tipo de relatório tem a sua estratégia de montagem. O conteúdo gerado por elas continua
 * verificado pelos cenários de relatorios.feature.
 */
class MontagemRelatorioTest {

    @Test
    void todoTipoDeRelatorioTemUmaEstrategia() {
        for (var tipo : TipoRelatorio.values()) {
            assertNotNull(MontagemRelatorio.para(tipo), tipo.name());
        }
    }

    @Test
    void escolheAEstrategiaPeloTipo() {
        assertInstanceOf(MontagemRelatorio.FrequenciaOcupacao.class, MontagemRelatorio.para(TipoRelatorio.FREQUENCIA_OCUPACAO));
        assertInstanceOf(MontagemRelatorio.MetasAcademia.class, MontagemRelatorio.para(TipoRelatorio.METAS_ACADEMIA));
    }

    @Test
    void personaisEAdesaoCompartilhamAMesmaEstrategia() {
        assertSame(MontagemRelatorio.para(TipoRelatorio.DESEMPENHO_PERSONAIS),
                MontagemRelatorio.para(TipoRelatorio.ADESAO_TREINOS));
    }
}
