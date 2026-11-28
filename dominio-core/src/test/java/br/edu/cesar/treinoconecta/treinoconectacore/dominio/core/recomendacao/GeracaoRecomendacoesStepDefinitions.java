package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.recomendacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.AdesaoPlano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.spi.IAdesaoPlanoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aulacoletiva.spi.IAulaColetivaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica.spi.IAvaliacaoFisicaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.execucaodeexercicio.spi.IExecucaoDeExercicioRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.meta.spi.IMetaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.Disponibilidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.NivelExperiencia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.ObjetivoAluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.PerfilAluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.PerfilAlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.spi.IPerfilAlunoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.personal.spi.IPersonalRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.Plano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.PlanoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.SituacaoPlano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.spi.IPlanoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.DiaSemana;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.spi.IPlanoDeTreinoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.recomendacao.spi.ICatalogoRecomendacaoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.recomendacao.spi.IRecomendacaoRepositorio;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/**
 * Geração e resposta de recomendações pelo RecomendacaoServico. Aluno, perfil e recomendações ficam em memória;
 * os registros de treino, avaliações e catálogo começam vazios.
 */
public class GeracaoRecomendacoesStepDefinitions {
    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final PerfisEmMemoria perfis = new PerfisEmMemoria();
    private final RecomendacoesEmMemoria recomendacoes = new RecomendacoesEmMemoria();
    private final IAdesaoPlanoRepositorio adesoes = mock(IAdesaoPlanoRepositorio.class);
    private final IPlanoRepositorio planos = mock(IPlanoRepositorio.class);
    private final RecomendacaoServico servico = new RecomendacaoServico(seguranca, recomendacoes, perfis, alunos,
            mock(IPersonalRepositorio.class), adesoes, planos, mock(IPlanoDeTreinoRepositorio.class),
            mock(IExecucaoDeExercicioRepositorio.class), mock(IAvaliacaoFisicaRepositorio.class), mock(IMetaRepositorio.class),
            mock(IAulaColetivaRepositorio.class), mock(ICatalogoRecomendacaoRepositorio.class), RelogioMemoria.ACADEMIA);
    private List<Recomendacao> geradas = List.of();
    private RuntimeException recusa;

    @Dado("que {string} e {string} são alunos com recomendações")
    public void alunos(String primeiro, String segundo) {
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante("20/11/2026", "08:00"));
        alunos.incluir(new Aluno(Optional.empty(), primeiro, "Mariana Costa"));
        alunos.incluir(new Aluno(Optional.empty(), segundo, "Rafael Lima"));
    }

    @Dado("que {string} tem matrícula ativa no plano mensal")
    public void matriculaAtiva(String usuario) {
        var identificador = new PlanoIdentificador("1");
        var mensal = new Plano(Optional.of(identificador), "Mensal", new BigDecimal("129.90"), 1, SituacaoPlano.ATIVO);
        var adesao = AdesaoPlano.aderir(aluno(usuario), mensal, LocalDate.of(2026, 9, 1));
        when(planos.buscarPorIdentificador(identificador)).thenReturn(mensal);
        when(adesoes.buscarAtivaDoAluno(aluno(usuario))).thenReturn(Optional.of(adesao));
    }

    @Dado("que {string} informou objetivo, nível e disponibilidade no perfil")
    public void perfilCompleto(String usuario) {
        var agora = RelogioMemoria.ACADEMIA.instant();
        perfis.incluir(PerfilAluno.vazio(aluno(usuario), agora).atualizarDadosDeTreino(ObjetivoAluno.HIPERTROFIA,
                NivelExperiencia.INICIANTE, new Disponibilidade(Set.of(DiaSemana.SEGUNDA, DiaSemana.QUARTA),
                        LocalTime.of(18, 0), LocalTime.of(21, 0)), agora));
    }

    @Dado("que {string} recebeu a recomendação de agendar a avaliação física")
    public void recebeu(String usuario) {
        matriculaAtiva(usuario);
        perfilCompleto(usuario);
        pedir(usuario);
    }

    @Quando("{string} pede novas recomendações")
    public void pedir(String usuario) {
        seguranca.autenticarAluno(usuario);
        try {
            geradas = servico.gerar();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    @Quando("{string} aceita a recomendação de {string}")
    public void aceitar(String usuario, String dono) {
        var recomendacao = daAluna(dono);
        seguranca.autenticarAluno(usuario);
        try {
            servico.aceitar(recomendacao.getIdentificador().orElseThrow());
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    @Quando("{string} recusa a recomendação de {string} dizendo {string}")
    public void recusar(String usuario, String dono, String motivo) {
        var recomendacao = daAluna(dono);
        seguranca.autenticarAluno(usuario);
        try {
            servico.recusar(recomendacao.getIdentificador().orElseThrow(), Optional.of(motivo));
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    @Quando("o prazo da recomendação de {string} termina")
    public void prazoTermina(String usuario) {
        var validade = daAluna(usuario).getValidade();
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante(validade.plusDays(1).format(
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")), "08:00"));
    }

    @Então("{string} recebe a recomendação {string}")
    public void recebeRecomendacao(String usuario, String titulo) {
        assertTrue(geradas.stream().anyMatch(r -> r.getTitulo().equals(titulo) && r.getAluno().equals(aluno(usuario))),
                "Recomendações geradas: " + geradas.stream().map(Recomendacao::getTitulo).toList());
        assertTrue(geradas.stream().allMatch(r -> !r.getJustificativa().isBlank()));
    }

    @Então("a recomendação de {string} fica {string}")
    public void situacao(String usuario, String situacao) {
        assertEquals(SituacaoRecomendacao.valueOf(situacao.toUpperCase()), daAluna(usuario).getSituacao());
    }

    @Então("o pedido de recomendações é recusado com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "O pedido deveria ter sido recusado");
        assertEquals(mensagem, recusa.getMessage());
    }

    @Então("o pedido de recomendações é recusado pedindo para completar o perfil")
    public void perfilIncompleto() {
        assertNotNull(recusa, "O pedido deveria ter sido recusado");
        assertTrue(recusa.getMessage().startsWith("Complete seu perfil para receber recomendações personalizadas"));
        assertTrue(recusa.getMessage().contains("objetivo"));
    }

    @Então("a resposta à recomendação é recusada com a mensagem {string}")
    public void respostaRecusada(String mensagem) {
        recusada(mensagem);
    }

    private AlunoIdentificador aluno(String usuario) {
        return alunos.buscarPorUsuario(usuario).getIdentificador().orElseThrow();
    }

    private Recomendacao daAluna(String usuario) {
        return recomendacoes.buscarPorAluno(aluno(usuario)).getFirst();
    }

    private static final class PerfisEmMemoria extends RepositorioMemoria<PerfilAlunoIdentificador, PerfilAluno>
            implements IPerfilAlunoRepositorio {
        @Override
        protected PerfilAluno identificar(PerfilAluno perfil, long numero) {
            return perfil;
        }
    }

    private static final class RecomendacoesEmMemoria extends RepositorioMemoria<RecomendacaoIdentificador, Recomendacao>
            implements IRecomendacaoRepositorio {
        @Override
        protected Recomendacao identificar(Recomendacao r, long numero) {
            return new Recomendacao(Optional.of(new RecomendacaoIdentificador(String.valueOf(numero))), r.getAluno(),
                    r.getCriterio(), r.getItem(), r.getTitulo(), r.getDescricao(), r.getJustificativa(), r.getEvidencias(),
                    r.getReferencias(), r.getSugestao(), r.getGeracao(), r.getValidade(), r.getSituacao(), r.getResposta(),
                    r.getPlanoGerado(), r.getCiencia());
        }

        @Override
        public List<Recomendacao> buscarPorAluno(AlunoIdentificador aluno) {
            return new ArrayList<>(registros.values().stream().filter(r -> r.getAluno().equals(aluno)).toList());
        }

        @Override
        public List<RecomendacaoIdentificador> buscarVencidas(LocalDate hoje, int limite) {
            return registros.values().stream().filter(r -> r.vencidaEm(hoje)).map(r -> r.getIdentificador().orElseThrow())
                    .limit(limite).toList();
        }
    }
}
