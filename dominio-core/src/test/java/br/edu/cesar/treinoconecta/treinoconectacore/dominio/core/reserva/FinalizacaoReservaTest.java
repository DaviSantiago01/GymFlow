package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.spi.IArmarioRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.spi.IReservaArmarioRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Strategy (Raul): cancelar e liberar o armário são duas estratégias de finalização da mesma reserva. */
class FinalizacaoReservaTest {
    private static final AlunoIdentificador ALUNO = new AlunoIdentificador("1");
    private static final Instant INICIO = Instant.parse("2026-11-30T12:00:00Z");

    private static ReservaArmario ativa() {
        return new ReservaArmario(Optional.of(new ReservaArmarioIdentificador("5")), ALUNO, new ArmarioCodigo("A-01"),
                INICIO.minusSeconds(600), INICIO, INICIO.plusSeconds(7200), Optional.empty(), SituacaoReserva.ATIVA);
    }

    @Test
    void cancelamentoPodeAcontecerAntesDoUso() {
        var antes = INICIO.minusSeconds(60);
        assertEquals(SituacaoReserva.CANCELADA, FinalizacaoReserva.CANCELAMENTO.finalizar(ativa(), ALUNO, antes).getSituacao());
    }

    @Test
    void liberacaoSoDepoisQueOUsoComecou() {
        var antes = INICIO.minusSeconds(60);
        assertThrows(IllegalStateException.class, () -> FinalizacaoReserva.LIBERACAO.finalizar(ativa(), ALUNO, antes));
        var depois = INICIO.plusSeconds(60);
        assertEquals(SituacaoReserva.ENCERRADA, FinalizacaoReserva.LIBERACAO.finalizar(ativa(), ALUNO, depois).getSituacao());
    }

    @Test
    void servicoUsaAEstrategiaDeCadaComando() {
        var seguranca = mock(ISegurancaServico.class);
        var alunos = mock(IAlunoRepositorio.class);
        var reservas = mock(IReservaArmarioRepositorio.class);
        when(seguranca.possuiAutorizacao("USUARIO")).thenReturn(true);
        when(seguranca.getUsuario()).thenReturn("u");
        when(alunos.bloquearPorUsuario("u")).thenReturn(new Aluno(Optional.of(ALUNO), "u", "Aluno"));
        var id = new ReservaArmarioIdentificador("5");
        when(reservas.bloquear(id)).thenReturn(ativa());
        var agora = INICIO.plusSeconds(60);
        var servico = new ReservaArmarioServico(seguranca, reservas, alunos, mock(IArmarioRepositorio.class),
                Clock.fixed(agora, ZoneOffset.UTC), evento -> { });

        var encerrada = servico.encerrar(id);

        assertEquals(SituacaoReserva.ENCERRADA, encerrada.getSituacao());
        verify(reservas).alterar(encerrada);
    }
}
