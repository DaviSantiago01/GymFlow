package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IHistoricoAlunoRepositorio;

/** Proxy (Pedro): mesma interface do repositório real, mas só deixa passar registros que cabem no banco. */
class HistoricoAlunoProtegidoTest {
    private static final AlunoIdentificador ALUNO = new AlunoIdentificador("1");
    private static final Instant AGORA = Instant.parse("2026-11-30T12:00:00Z");

    private final IHistoricoAlunoRepositorio real = mock(IHistoricoAlunoRepositorio.class);
    private final IHistoricoAlunoRepositorio proxy = new HistoricoAlunoProtegido(real);

    @Test
    void repassaRegistroValidoSemMudar() {
        proxy.registrar(ALUNO, TipoAlteracaoAluno.BLOQUEIO, "Bloqueio: pendência", "gestor", AGORA);
        verify(real).registrar(ALUNO, TipoAlteracaoAluno.BLOQUEIO, "Bloqueio: pendência", "gestor", AGORA);
    }

    @Test
    void encurtaDescricaoQueNaoCabeNaColuna() {
        // Motivo de bloqueio no limite permitido + o prefixo usado pelo serviço passa dos 250 caracteres do banco.
        var descricao = "Bloqueio: " + "x".repeat(BloqueioAluno.TAMANHO_MOTIVO);

        proxy.registrar(ALUNO, TipoAlteracaoAluno.BLOQUEIO, descricao, "gestor", AGORA);

        var gravada = ArgumentCaptor.forClass(String.class);
        verify(real).registrar(eq(ALUNO), eq(TipoAlteracaoAluno.BLOQUEIO), gravada.capture(), eq("gestor"), eq(AGORA));
        assertEquals(HistoricoAlunoProtegido.TAMANHO_DESCRICAO, gravada.getValue().length());
        assertTrue(gravada.getValue().endsWith("..."));
    }

    @Test
    void barraRegistroSemDescricaoAntesDeChegarAoRepositorio() {
        assertThrows(IllegalArgumentException.class,
                () -> proxy.registrar(ALUNO, TipoAlteracaoAluno.CADASTRO, "  ", "gestor", AGORA));
        verify(real, never()).registrar(any(), any(), anyString(), anyString(), any());
    }
}
