package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Autorizacao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.spi.IAulaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.spi.IProfissionalRepositorio;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

/** Observer (Lucas): o cancelamento da aula avisa todos os ouvintes registrados. */
class OuvinteAulaTest {
    private static final Instant AGORA = Instant.parse("2026-11-30T12:00:00Z");
    private static final AulaIdentificador ID = new AulaIdentificador("7");

    @Test
    void cancelarAulaAvisaOsOuvintesDepoisDeGravar() {
        var seguranca = mock(ISegurancaServico.class);
        var aulas = mock(IAulaRepositorio.class);
        when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
        var aberta = new Aula(Optional.of(ID), "Pilates", "Pilates", Optional.empty(), LocalDate.parse("2026-12-02"),
                new PeriodoAula(LocalTime.of(8, 0), LocalTime.of(9, 0)), 10, new ProfissionalIdentificador("3"),
                SituacaoAula.ABERTA);
        when(aulas.bloquear(ID)).thenReturn(aberta);
        var servico = new AulaServico(seguranca, aulas, mock(IAlunoRepositorio.class),
                mock(IProfissionalRepositorio.class), Clock.fixed(AGORA, ZoneOffset.UTC));
        var avisos = new ArrayList<String>();
        servico.adicionarOuvinte((id, aula, instante) -> avisos.add(aula.titulo() + " cancelada"));

        var cancelada = servico.cancelar(ID);

        assertEquals(SituacaoAula.CANCELADA, cancelada.situacao());
        assertEquals(1, avisos.size());
        var ordem = inOrder(aulas);
        ordem.verify(aulas).alterar(any());
        // O ouvinte padrão continua cancelando as inscrições, como antes.
        ordem.verify(aulas).cancelarInscritos(ID, "Pilates", OffsetDateTime.ofInstant(AGORA, ZoneOffset.UTC));
    }

    @Test
    void ouvinteRemovidoNaoEhMaisAvisado() {
        var seguranca = mock(ISegurancaServico.class);
        var aulas = mock(IAulaRepositorio.class);
        when(seguranca.possuiAutorizacao(Autorizacao.ADMINISTRADOR.name())).thenReturn(true);
        when(aulas.bloquear(ID)).thenReturn(new Aula(Optional.of(ID), "Yoga", "Yoga", Optional.empty(),
                LocalDate.parse("2026-12-02"), new PeriodoAula(LocalTime.of(8, 0), LocalTime.of(9, 0)), 10,
                new ProfissionalIdentificador("3"), SituacaoAula.ABERTA));
        var servico = new AulaServico(seguranca, aulas, mock(IAlunoRepositorio.class),
                mock(IProfissionalRepositorio.class), Clock.fixed(AGORA, ZoneOffset.UTC));
        var avisos = new ArrayList<String>();
        OuvinteAula ouvinte = (id, aula, instante) -> avisos.add("aviso");
        servico.adicionarOuvinte(ouvinte);
        servico.removerOuvinte(ouvinte);

        servico.cancelar(ID);

        assertEquals(0, avisos.size());
    }
}
