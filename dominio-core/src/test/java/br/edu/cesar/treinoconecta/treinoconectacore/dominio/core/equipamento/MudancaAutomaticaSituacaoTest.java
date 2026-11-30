package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;

/** Template Method (Davi): o roteiro é do pai, os detalhes são das subclasses. */
class MudancaAutomaticaSituacaoTest {
    private static final LocalDate HOJE = LocalDate.parse("2026-11-30");

    private final EquipamentoServico operacao = mock(EquipamentoServico.class);

    private static Equipamento esteira(SituacaoEquipamento situacao) {
        var dados = new DadosEquipamento("PAT-1", Optional.empty(), "Esteira", TipoEquipamento.CARDIO, "Marca",
                "Modelo", LocalDate.parse("2025-01-10"), 90);
        return new Equipamento(Optional.of(new EquipamentoIdentificador("1")), dados, AreaEquipamento.CARDIO, situacao,
                Optional.empty());
    }

    /** Subclasse de teste: só responde aos passos abstratos e ao gancho. */
    private static MudancaAutomaticaSituacao paraManutencao(boolean aplicavel) {
        return new MudancaAutomaticaSituacao() {
            @Override
            protected boolean deveAplicar(Equipamento equipamento) {
                return aplicavel;
            }

            @Override
            protected SituacaoEquipamento situacaoDestino() {
                return SituacaoEquipamento.EM_MANUTENCAO;
            }

            @Override
            protected String motivo() {
                return "Teste";
            }
        };
    }

    @Test
    void registraAMudancaComOMotivoDaSubclasse() {
        when(operacao.hoje()).thenReturn(HOJE);
        var atual = esteira(SituacaoEquipamento.DISPONIVEL);

        assertTrue(paraManutencao(true).aplicar(operacao, atual));

        verify(operacao).registrarMudanca(eq(atual), eq(atual.mudar(atual.area(), SituacaoEquipamento.EM_MANUTENCAO)),
                eq(HOJE), eq(Optional.empty()), eq(Optional.of("Teste")));
    }

    @Test
    void naoRepeteRegistroQuandoJaEstaNaSituacaoDeDestino() {
        assertFalse(paraManutencao(true).aplicar(operacao, esteira(SituacaoEquipamento.EM_MANUTENCAO)));
        verify(operacao, never()).registrarMudanca(any(), any(), any(), any(), any());
    }

    @Test
    void respeitaOGanchoDaSubclasse() {
        assertFalse(paraManutencao(false).aplicar(operacao, esteira(SituacaoEquipamento.DISPONIVEL)));
        verify(operacao, never()).registrarMudanca(any(), any(), any(), any(), any());
    }
}
