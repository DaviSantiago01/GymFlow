package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio;

import java.util.List;
import java.util.Objects;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.metaacademia.MetaAcademia;

/**
 * Monta o conteúdo de cada tipo de relatório a partir da análise dos registros. É o contexto do padrão Strategy: escolhe
 * a {@link MontagemRelatorio} do tipo pedido e deixa que ela preencha as seções.
 */
public final class GeradorConteudo {
    private final AnaliseAcademia analise;
    private final PeriodoAnalise periodo;
    private final boolean comparar;

    public GeradorConteudo(AnaliseAcademia analise, PeriodoAnalise periodo, boolean comparar) {
        this.analise = Objects.requireNonNull(analise);
        this.periodo = Objects.requireNonNull(periodo);
        this.comparar = comparar;
    }

    public ConteudoRelatorio gerar(TipoRelatorio tipo, Agrupamento agrupamento, List<MetaAcademia> metas) {
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(agrupamento);
        var secoes = new SecoesRelatorio(analise, periodo, agrupamento, metas, comparar);
        MontagemRelatorio.para(tipo).montar(secoes);
        return secoes.montar();
    }
}
