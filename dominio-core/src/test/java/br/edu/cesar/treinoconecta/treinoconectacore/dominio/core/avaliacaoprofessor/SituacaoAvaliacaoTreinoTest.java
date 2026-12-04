package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor.spi.IAvaliacaoProfessorRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.Treino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.TreinoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.spi.ITreinoRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** State (Raul, F017): a situação do treino decide se ele aceita a avaliação do professor. */
class SituacaoAvaliacaoTreinoTest {
    private static final AlunoIdentificador ALUNO = new AlunoIdentificador("1");
    private static final TreinoIdentificador ID = new TreinoIdentificador("4");
    private static final Instant INICIO = Instant.parse("2026-11-30T12:00:00Z");
    private static final Instant TERMINO = INICIO.plusSeconds(3600);
    private static final NotasAvaliacao NOTAS = new NotasAvaliacao(5, 4, 5, 4, 3);

    private static Treino treino(boolean concluido) {
        return new Treino(Optional.of(ID), ALUNO, new ProfessorIdentificador("7"), "Musculação", INICIO, TERMINO,
                concluido, false);
    }

    @Test
    void situacaoDependeDaConclusaoEDaAvaliacaoAnterior() {
        assertEquals(SituacaoAvaliacaoTreino.AGUARDANDO_CONCLUSAO, SituacaoAvaliacaoTreino.de(treino(false), false, TERMINO));
        assertEquals(SituacaoAvaliacaoTreino.AGUARDANDO_CONCLUSAO, SituacaoAvaliacaoTreino.de(treino(true), false, TERMINO.minusSeconds(1)));
        assertEquals(SituacaoAvaliacaoTreino.AVALIAVEL, SituacaoAvaliacaoTreino.de(treino(true), false, TERMINO));
        assertEquals(SituacaoAvaliacaoTreino.AVALIADO, SituacaoAvaliacaoTreino.de(treino(true), true, TERMINO));
    }

    @Test
    void soOTreinoAvaliavelCriaAAvaliacao() {
        assertTrue(SituacaoAvaliacaoTreino.AVALIAVEL.podeAvaliar());
        var avaliacao = SituacaoAvaliacaoTreino.AVALIAVEL.avaliar(treino(true), NOTAS, Optional.of("Ótima aula"), TERMINO);
        assertEquals(ALUNO, avaliacao.aluno());
        assertEquals(new ProfessorIdentificador("7"), avaliacao.professor());
        assertEquals(Optional.of(ID), avaliacao.treino());
        assertEquals(TERMINO, avaliacao.criacao());

        assertFalse(SituacaoAvaliacaoTreino.AGUARDANDO_CONCLUSAO.podeAvaliar());
        assertEquals(SituacaoAvaliacaoTreino.NAO_CONCLUIDO, assertThrows(IllegalStateException.class,
                () -> SituacaoAvaliacaoTreino.AGUARDANDO_CONCLUSAO.avaliar(treino(false), NOTAS, Optional.empty(), TERMINO)).getMessage());
        assertFalse(SituacaoAvaliacaoTreino.AVALIADO.podeAvaliar());
        assertEquals(SituacaoAvaliacaoTreino.JA_AVALIADO, assertThrows(IllegalStateException.class,
                () -> SituacaoAvaliacaoTreino.AVALIADO.avaliar(treino(true), NOTAS, Optional.empty(), TERMINO)).getMessage());
    }

    @Test
    void servicoPedeAvaliacaoASituacaoDoTreino() {
        var seguranca = mock(ISegurancaServico.class);
        var alunos = mock(IAlunoRepositorio.class);
        var treinos = mock(ITreinoRepositorio.class);
        var avaliacoes = mock(IAvaliacaoProfessorRepositorio.class);
        when(seguranca.possuiAutorizacao("USUARIO")).thenReturn(true);
        when(seguranca.getUsuario()).thenReturn("u");
        when(alunos.bloquearPorUsuario("u")).thenReturn(new Aluno(Optional.of(ALUNO), "u", "Aluno"));
        when(treinos.bloquear(ID)).thenReturn(treino(true));
        when(avaliacoes.jaAvaliou(ID)).thenReturn(true);
        var servico = new AvaliacaoProfessorServico(seguranca, avaliacoes, alunos, treinos,
                Clock.fixed(TERMINO.plusSeconds(60), ZoneOffset.UTC), evento -> { });

        var erro = assertThrows(IllegalStateException.class, () -> servico.avaliar(ID, NOTAS, Optional.empty()));

        assertEquals(SituacaoAvaliacaoTreino.JA_AVALIADO, erro.getMessage());
        verify(avaliacoes, never()).registrarParticipacao(any());
        verify(avaliacoes, never()).incluir(any());
    }
}
