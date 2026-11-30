package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.metaacademia.MetaAcademia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.ConteudoRelatorio.CumprimentoMeta;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.ConteudoRelatorio.ValorIndicador;

/**
 * Contexto entregue às estratégias de {@link MontagemRelatorio}: dá acesso à análise do período e guarda as seções que
 * cada estratégia decide preencher. As seções que ninguém preenche saem vazias no conteúdo final.
 */
final class SecoesRelatorio {
    private final AnaliseAcademia analise;
    private final PeriodoAnalise periodo;
    private final Agrupamento agrupamento;
    private final List<MetaAcademia> metas;
    private final boolean comparar;
    private final boolean anteriorComDados;

    private final List<ValorIndicador> indicadores = new ArrayList<>();
    private List<ConteudoRelatorio.ResultadoGrupo> grupos = List.of();
    private Optional<ConteudoRelatorio.MovimentoAlunos> movimento = Optional.empty();
    private List<ConteudoRelatorio.ResultadoPlano> planos = List.of();
    private Optional<ConteudoRelatorio.Ocupacao> ocupacao = Optional.empty();
    private Optional<ConteudoRelatorio.Financeiro> financeiro = Optional.empty();
    private List<ConteudoRelatorio.DesempenhoPersonal> personais = List.of();
    private List<ConteudoRelatorio.AlunoEmRisco> emRisco = List.of();
    private List<CumprimentoMeta> cumprimentos = List.of();

    SecoesRelatorio(AnaliseAcademia analise, PeriodoAnalise periodo, Agrupamento agrupamento, List<MetaAcademia> metas,
            boolean comparar) {
        this.analise = Objects.requireNonNull(analise);
        this.periodo = Objects.requireNonNull(periodo);
        this.agrupamento = Objects.requireNonNull(agrupamento);
        this.metas = List.copyOf(metas);
        this.comparar = comparar;
        this.anteriorComDados = comparar && analise.possuiDados(periodo.anterior());
    }

    AnaliseAcademia analise() { return analise; }
    PeriodoAnalise periodo() { return periodo; }
    List<MetaAcademia> metas() { return metas; }

    /** Acrescenta o indicador com o valor do período e, quando pedido, a comparação com o período anterior. */
    void indicador(IndicadorAcademia indicador) {
        var atual = analise.valor(indicador, periodo);
        if (!comparar) {
            indicadores.add(new ValorIndicador(indicador, atual, Optional.empty(), Optional.empty()));
            return;
        }
        var anterior = anteriorComDados ? Optional.of(analise.valor(indicador, periodo.anterior()))
                : Optional.<BigDecimal>empty();
        indicadores.add(new ValorIndicador(indicador, atual, anterior,
                Optional.of(Variacao.calcular(atual, anterior, indicador.getSentido()))));
    }

    void indicadorApurado(IndicadorAcademia indicador, BigDecimal realizado) {
        indicadores.add(new ValorIndicador(indicador, realizado, Optional.empty(), Optional.empty()));
    }

    void grupos() { grupos = analise.grupos(periodo, agrupamento); }
    void movimento() { movimento = Optional.of(analise.movimento(periodo)); }
    void planos() { planos = analise.resultadosPorPlano(periodo); }
    void ocupacao() { ocupacao = Optional.of(analise.ocupacao(periodo)); }
    void financeiro() { financeiro = Optional.of(analise.financeiro(periodo)); }
    void personais(List<ConteudoRelatorio.DesempenhoPersonal> valor) { personais = List.copyOf(valor); }
    void alunosEmRisco(List<ConteudoRelatorio.AlunoEmRisco> valor) { emRisco = List.copyOf(valor); }
    void cumprimentos(List<CumprimentoMeta> valor) { cumprimentos = List.copyOf(valor); }

    ConteudoRelatorio montar() {
        return new ConteudoRelatorio(analise.resumo(periodo), indicadores, grupos, movimento, planos, ocupacao,
                financeiro, personais, emRisco, cumprimentos);
    }
}
