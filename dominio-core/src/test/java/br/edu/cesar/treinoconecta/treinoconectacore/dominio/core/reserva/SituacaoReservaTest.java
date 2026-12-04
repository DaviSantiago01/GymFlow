package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** State (Raul, F001): a situação da reserva decide quais transições ela aceita. */
class SituacaoReservaTest {
    private static final AlunoIdentificador ALUNO = new AlunoIdentificador("1");
    private static final Instant INICIO = Instant.parse("2026-11-30T12:00:00Z");
    private static final Instant TERMINO = INICIO.plusSeconds(7200);

    private static ReservaArmario ativa() {
        return new ReservaArmario(Optional.of(new ReservaArmarioIdentificador("5")), ALUNO, new ArmarioCodigo("A-01"),
                INICIO.minusSeconds(600), INICIO, TERMINO, Optional.empty(), SituacaoReserva.ATIVA);
    }

    @Test
    void reservaAtivaAceitaCancelarEncerrarEVencer() {
        assertTrue(ativa().ativaEm(INICIO));
        assertEquals(SituacaoReserva.CANCELADA, ativa().cancelar(ALUNO, INICIO.minusSeconds(60)).getSituacao());
        assertEquals(SituacaoReserva.ENCERRADA, ativa().encerrar(ALUNO, INICIO.plusSeconds(60)).getSituacao());
        var vencida = ativa().vencer(TERMINO.plusSeconds(60));
        assertEquals(SituacaoReserva.VENCIDA, vencida.getSituacao());
        assertEquals(Optional.of(TERMINO), vencida.getEncerramento());
    }

    @Test
    void reservaAtivaSoEncerraDepoisQueOUsoComecou() {
        var erro = assertThrows(IllegalStateException.class, () -> ativa().encerrar(ALUNO, INICIO.minusSeconds(60)));
        assertEquals(SituacaoReserva.USO_NAO_COMECOU, erro.getMessage());
    }

    @Test
    void reservaAtivaQueNaoVenceuContinuaIgual() {
        var reserva = ativa();
        assertSame(reserva, reserva.vencer(INICIO));
    }

    @Test
    void estadosFinaisRecusamNovasTransicoes() {
        var momento = INICIO.plusSeconds(60);
        for (var finalizada : new ReservaArmario[] {ativa().cancelar(ALUNO, INICIO.minusSeconds(60)),
                ativa().encerrar(ALUNO, momento), ativa().vencer(TERMINO)}) {
            assertFalse(finalizada.ativaEm(momento));
            assertEquals(SituacaoReserva.JA_FINALIZADA,
                    assertThrows(IllegalStateException.class, () -> finalizada.cancelar(ALUNO, momento)).getMessage());
            assertEquals(SituacaoReserva.JA_FINALIZADA,
                    assertThrows(IllegalStateException.class, () -> finalizada.encerrar(ALUNO, momento)).getMessage());
            assertSame(finalizada, finalizada.vencer(TERMINO.plusSeconds(60)));
        }
    }

    @Test
    void reservaAtivaDepoisDoTerminoJaEstaFinalizada() {
        var erro = assertThrows(IllegalStateException.class, () -> ativa().cancelar(ALUNO, TERMINO));
        assertEquals(SituacaoReserva.JA_FINALIZADA, erro.getMessage());
    }

    @Test
    void contextoConfereOResponsavelAntesDeDelegar() {
        assertThrows(NaoAutorizadoExcecao.class, () -> ativa().cancelar(new AlunoIdentificador("2"), INICIO));
    }
}
