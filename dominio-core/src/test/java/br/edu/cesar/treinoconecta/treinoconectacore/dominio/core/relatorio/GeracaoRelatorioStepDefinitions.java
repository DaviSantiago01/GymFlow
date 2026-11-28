package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.SituacaoAdesao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aulacoletiva.spi.IAulaColetivaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.metaacademia.spi.IMetaAcademiaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.personal.spi.IPersonalRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.spi.IPlanoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.spi.IFonteDadosRelatorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.spi.IRelatorioRepositorio;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/** Geração de relatórios pelo RelatorioServico, com os registros da academia fornecidos por uma fonte em memória. */
public class GeracaoRelatorioStepDefinitions {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final List<Relatorio> guardados = new ArrayList<>();
    private final List<DadosAcademia.EntradaDado> entradas = new ArrayList<>();
    private final RelatorioServico servico = new RelatorioServico(seguranca, new RelatoriosEmMemoria(), new FonteEmMemoria(),
            mock(IMetaAcademiaRepositorio.class), mock(IPlanoRepositorio.class), mock(IPersonalRepositorio.class),
            mock(IAulaColetivaRepositorio.class), RelogioMemoria.ACADEMIA);
    private Relatorio gerado;
    private RuntimeException recusa;

    @Dado("que a academia registrou {int} entradas de alunos em outubro de 2026")
    public void entradas(int quantidade) {
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante("28/11/2026", "09:00"));
        for (int i = 0; i < quantidade; i++) {
            var momento = LocalDateTime.of(LocalDate.of(2026, 10, 5 + i * 7), LocalTime.of(7, 30));
            entradas.add(new DadosAcademia.EntradaDado(String.valueOf(i % 2 + 1), momento, Instant.parse("2026-10-01T00:00:00Z")));
        }
    }

    @Dado("que a academia não registrou entradas de alunos em outubro de 2026")
    public void semEntradas() {
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante("28/11/2026", "09:00"));
    }

    @Quando("o gestor gera o relatório de {string} de {word} a {word}")
    public void gestorGera(String titulo, String inicio, String fim) {
        seguranca.autenticar("fernanda.lima", "ADMINISTRADOR");
        gerar(titulo, inicio, fim);
    }

    @Quando("o personal gera o relatório de {string} de {word} a {word}")
    public void personalGera(String titulo, String inicio, String fim) {
        seguranca.autenticar("carlos.lima", "PERSONAL");
        gerar(titulo, inicio, fim);
    }

    @Então("o relatório de {string} fica guardado na versão {int} em nome de {string}")
    public void guardado(String titulo, int versao, String nome) {
        assertNotNull(gerado, "O relatório deveria ter sido gerado");
        assertEquals(1, guardados.size());
        assertEquals(titulo, gerado.getTipo().getTitulo());
        assertEquals(versao, gerado.getVersao());
        assertEquals(nome, gerado.getUsuarioNome());
    }

    @Então("o relatório cobre o período de {word} a {word}")
    public void periodo(String inicio, String fim) {
        assertEquals(LocalDate.parse(inicio, DATA), gerado.getPeriodo().inicio());
        assertEquals(LocalDate.parse(fim, DATA), gerado.getPeriodo().fim());
    }

    @Então("a geração do relatório é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A geração deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
        assertTrue(guardados.isEmpty());
    }

    private void gerar(String titulo, String inicio, String fim) {
        var tipo = Arrays.stream(TipoRelatorio.values()).filter(t -> t.getTitulo().equals(titulo)).findFirst().orElseThrow();
        try {
            gerado = servico.gerar(tipo, LocalDate.parse(inicio, DATA), LocalDate.parse(fim, DATA), Agrupamento.SEMANA,
                    FiltrosRelatorio.nenhum(), false);
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    private final class RelatoriosEmMemoria implements IRelatorioRepositorio {
        @Override
        public Relatorio incluir(Relatorio relatorio) {
            guardados.add(relatorio);
            return relatorio;
        }

        @Override
        public boolean existePorIdentificador(RelatorioIdentificador identificador) {
            return guardados.stream().anyMatch(r -> r.getIdentificador().equals(Optional.of(identificador)));
        }

        @Override
        public Relatorio buscarPorIdentificador(RelatorioIdentificador identificador) {
            return guardados.stream().filter(r -> r.getIdentificador().equals(Optional.of(identificador))).findFirst().orElseThrow();
        }

        @Override
        public Relatorio bloquear(RelatorioIdentificador identificador) {
            return buscarPorIdentificador(identificador);
        }

        @Override
        public void alterar(Relatorio relatorio) {
            throw new UnsupportedOperationException("Relatórios gerados não são alterados nestes cenários");
        }

        @Override
        public void excluir(RelatorioIdentificador identificador) {
            throw new UnsupportedOperationException("Relatórios gerados não são excluídos");
        }
    }

    /** Dois alunos com matrícula ativa desde agosto e as entradas informadas no cenário. */
    private final class FonteEmMemoria implements IFonteDadosRelatorio {
        @Override
        public DadosAcademia carregar(LocalDate desde, LocalDate ate) {
            var inicio = LocalDate.of(2026, 8, 1);
            var matriculas = List.of(
                    new DadosAcademia.MatriculaDado("1", "1", "1", 1, inicio, Optional.empty(), SituacaoAdesao.ATIVA),
                    new DadosAcademia.MatriculaDado("2", "2", "1", 1, inicio, Optional.empty(), SituacaoAdesao.ATIVA));
            var alunos = List.of(new DadosAcademia.AlunoDado("1", "Mariana Costa", Optional.empty(), Optional.empty()),
                    new DadosAcademia.AlunoDado("2", "Rafael Lima", Optional.empty(), Optional.empty()));
            var noPeriodo = entradas.stream().filter(e -> !e.dataHora().toLocalDate().isBefore(desde)
                    && !e.dataHora().toLocalDate().isAfter(ate)).toList();
            return new DadosAcademia(matriculas, List.of(), noPeriodo, List.of(), List.of(), List.of(), List.of(), List.of(),
                    List.of(), alunos, List.of(), List.of(new DadosAcademia.PlanoDado("1", "Mensal")));
        }

        @Override
        public Set<String> modalidades() {
            return Set.of();
        }

        @Override
        public String nomeDoUsuario(String usuario) {
            return usuario.equals("fernanda.lima") ? "Fernanda Lima" : "Carlos Lima";
        }

        @Override
        public List<String> alteracoesApos(PeriodoAnalise periodo, Instant geracao) {
            return List.of();
        }
    }
}
