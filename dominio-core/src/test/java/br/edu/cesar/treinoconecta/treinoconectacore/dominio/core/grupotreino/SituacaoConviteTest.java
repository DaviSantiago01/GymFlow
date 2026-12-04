package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

/** State (Raul, F018): a situação de cada convite decide quais transições ele aceita. */
class SituacaoConviteTest {
    private static final AlunoIdentificador ALUNO = new AlunoIdentificador("1");
    private static final Instant ENVIO = Instant.parse("2026-11-30T10:00:00Z");
    private static final Instant PRAZO = ENVIO.plusSeconds(7200);
    private static final Instant INICIO = PRAZO.plusSeconds(3600);
    private static final Instant ANTES = PRAZO.minusSeconds(60);

    private static ConviteTreino treino(SituacaoConviteTreino situacao) {
        return new ConviteTreino(Optional.of(9L), ALUNO, situacao, ENVIO, Optional.empty(), Optional.empty(), Optional.empty());
    }

    private static ConviteGrupo grupo(SituacaoConviteGrupo situacao) {
        return new ConviteGrupo(Optional.of(3L), ALUNO, situacao, ENVIO, Optional.empty());
    }

    @Test
    void convitePendenteDeTreinoPodeSerConfirmadoOuRecusadoAntesDoPrazo() {
        var confirmado = treino(SituacaoConviteTreino.PENDENTE).responder(ALUNO, true, PRAZO, ANTES);
        assertEquals(SituacaoConviteTreino.CONFIRMADO, confirmado.situacao());
        assertEquals(Optional.of(ANTES), confirmado.resposta());
        assertTrue(confirmado.ocupaVaga());
        var recusado = treino(SituacaoConviteTreino.PENDENTE).responder(ALUNO, false, PRAZO, ANTES);
        assertEquals(SituacaoConviteTreino.RECUSADO, recusado.situacao());
        assertFalse(recusado.ocupaVaga());
    }

    @Test
    void convitePendenteExpiraNoPrazoEDepoisNaoAceitaResposta() {
        var pendente = treino(SituacaoConviteTreino.PENDENTE);
        assertEquals(SituacaoConviteTreino.PENDENTE, pendente.situacaoEm(PRAZO, ANTES));
        assertEquals(SituacaoConviteTreino.EXPIRADO, pendente.situacaoEm(PRAZO, PRAZO));
        assertSame(pendente, pendente.expirar(PRAZO, ANTES));
        assertEquals(SituacaoConviteTreino.EXPIRADO, pendente.expirar(PRAZO, PRAZO).situacao());
        var erro = assertThrows(IllegalStateException.class, () -> pendente.responder(ALUNO, true, PRAZO, PRAZO));
        assertEquals(SituacaoConviteTreino.NAO_PENDENTE, erro.getMessage());
    }

    @Test
    void soAPresencaConfirmadaPodeSerCanceladaPeloAluno() {
        var confirmado = treino(SituacaoConviteTreino.CONFIRMADO);
        var cancelado = confirmado.cancelarPresenca(ALUNO, INICIO, INICIO.minusSeconds(3600));
        assertEquals(SituacaoConviteTreino.CANCELADO, cancelado.situacao());
        assertEquals(Optional.of("DESISTENCIA"), cancelado.motivo());
        assertThrows(IllegalStateException.class, () -> confirmado.cancelarPresenca(ALUNO, INICIO, INICIO.minusSeconds(3599)));
        var erro = assertThrows(IllegalStateException.class,
                () -> treino(SituacaoConviteTreino.PENDENTE).cancelarPresenca(ALUNO, INICIO, ANTES));
        assertEquals(SituacaoConviteTreino.SEM_PRESENCA, erro.getMessage());
    }

    @Test
    void estadosFinaisDoTreinoPermanecemComoEstao() {
        for (var situacao : new SituacaoConviteTreino[] {SituacaoConviteTreino.RECUSADO, SituacaoConviteTreino.EXPIRADO,
                SituacaoConviteTreino.CANCELADO}) {
            var convite = treino(situacao);
            assertSame(convite, convite.cancelar(ANTES, "TREINO_CANCELADO"));
            assertSame(convite, convite.expirar(PRAZO, PRAZO));
            assertEquals(situacao, convite.situacaoEm(PRAZO, PRAZO));
            assertThrows(IllegalStateException.class, () -> convite.responder(ALUNO, true, PRAZO, ANTES));
            assertThrows(IllegalStateException.class, () -> convite.cancelarPresenca(ALUNO, INICIO, ANTES));
        }
        for (var situacao : new SituacaoConviteTreino[] {SituacaoConviteTreino.PENDENTE, SituacaoConviteTreino.CONFIRMADO}) {
            var cancelado = treino(situacao).cancelar(ANTES, "AULA_CANCELADA");
            assertEquals(SituacaoConviteTreino.CANCELADO, cancelado.situacao());
            assertEquals(Optional.of("AULA_CANCELADA"), cancelado.motivo());
        }
    }

    @Test
    void convitePendenteDeGrupoPodeSerAceitoRecusadoOuCancelado() {
        assertTrue(SituacaoConviteGrupo.PENDENTE.aguardaResposta());
        assertEquals(SituacaoConviteGrupo.ACEITO, grupo(SituacaoConviteGrupo.PENDENTE).responder(ALUNO, true, ANTES).situacao());
        assertEquals(SituacaoConviteGrupo.RECUSADO, grupo(SituacaoConviteGrupo.PENDENTE).responder(ALUNO, false, ANTES).situacao());
        var cancelado = grupo(SituacaoConviteGrupo.PENDENTE).cancelar(ANTES);
        assertEquals(SituacaoConviteGrupo.CANCELADO, cancelado.situacao());
        assertEquals(Optional.of(ANTES), cancelado.resposta());
    }

    @Test
    void conviteDeGrupoJaRespondidoRecusaNovaResposta() {
        for (var situacao : new SituacaoConviteGrupo[] {SituacaoConviteGrupo.ACEITO, SituacaoConviteGrupo.RECUSADO,
                SituacaoConviteGrupo.CANCELADO}) {
            var convite = grupo(situacao);
            assertFalse(situacao.aguardaResposta());
            var erro = assertThrows(IllegalStateException.class, () -> convite.responder(ALUNO, true, ANTES));
            assertEquals(SituacaoConviteGrupo.JA_RESPONDIDO, erro.getMessage());
            assertSame(convite, convite.cancelar(ANTES));
        }
    }

    @Test
    void somenteODestinatarioPodeResponder() {
        var outro = new AlunoIdentificador("2");
        assertThrows(NaoAutorizadoExcecao.class, () -> grupo(SituacaoConviteGrupo.PENDENTE).responder(outro, true, ANTES));
        assertThrows(NaoAutorizadoExcecao.class, () -> treino(SituacaoConviteTreino.PENDENTE).responder(outro, true, PRAZO, ANTES));
    }
}
