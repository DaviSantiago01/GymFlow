package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.ConteudoRelatorio.CumprimentoMeta;

/**
 * Padrão Strategy.
 * <p>
 * Cada tipo de relatório (F015) tem a sua receita de montagem: quais indicadores calcular e quais seções exibir. Antes
 * isso era um {@code switch} grande dentro do gerador; agora cada receita é uma estratégia e o
 * {@link GeradorConteudo} só escolhe a estratégia certa pelo tipo pedido. Para criar um relatório novo basta escrever
 * outra estratégia e registrá-la em {@link #para(TipoRelatorio)}.
 */
@FunctionalInterface
interface MontagemRelatorio {

    void montar(SecoesRelatorio secoes);

    static MontagemRelatorio para(TipoRelatorio tipo) {
        return Objects.requireNonNull(ESTRATEGIAS.get(Objects.requireNonNull(tipo)), "Tipo de relatório sem montagem");
    }

    Map<TipoRelatorio, MontagemRelatorio> ESTRATEGIAS = estrategias();

    private static Map<TipoRelatorio, MontagemRelatorio> estrategias() {
        var mapa = new EnumMap<TipoRelatorio, MontagemRelatorio>(TipoRelatorio.class);
        mapa.put(TipoRelatorio.DESEMPENHO_GERAL, new DesempenhoGeral());
        mapa.put(TipoRelatorio.MATRICULAS_EVASAO, new MatriculasEvasao());
        mapa.put(TipoRelatorio.FREQUENCIA_OCUPACAO, new FrequenciaOcupacao());
        mapa.put(TipoRelatorio.RECEITA_INADIMPLENCIA, new ReceitaInadimplencia());
        var personais = new DesempenhoPersonais();
        mapa.put(TipoRelatorio.DESEMPENHO_PERSONAIS, personais);
        mapa.put(TipoRelatorio.ADESAO_TREINOS, personais);
        mapa.put(TipoRelatorio.RISCO_EVASAO, new RiscoEvasao());
        mapa.put(TipoRelatorio.METAS_ACADEMIA, new MetasAcademia());
        return Map.copyOf(mapa);
    }

    /** Visão completa: todos os indicadores, evolução por grupo, movimento de alunos e resultado por plano. */
    final class DesempenhoGeral implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            for (var indicador : IndicadorAcademia.values()) {
                secoes.indicador(indicador);
            }
            secoes.grupos();
            secoes.movimento();
            secoes.planos();
        }
    }

    final class MatriculasEvasao implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            for (var indicador : List.of(IndicadorAcademia.ALUNOS_ATIVOS, IndicadorAcademia.NOVAS_MATRICULAS,
                    IndicadorAcademia.REATIVACOES, IndicadorAcademia.TAXA_EVASAO, IndicadorAcademia.TAXA_RENOVACAO)) {
                secoes.indicador(indicador);
            }
            secoes.grupos();
            secoes.movimento();
            secoes.planos();
        }
    }

    final class FrequenciaOcupacao implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            secoes.indicador(IndicadorAcademia.FREQUENCIA_MEDIA);
            secoes.grupos();
            secoes.ocupacao();
        }
    }

    final class ReceitaInadimplencia implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            secoes.indicador(IndicadorAcademia.RECEITA_LIQUIDA);
            secoes.indicador(IndicadorAcademia.TAXA_INADIMPLENCIA);
            secoes.grupos();
            secoes.financeiro();
            secoes.planos();
        }
    }

    /**
     * Serve ao desempenho dos personais e à adesão aos treinos. Os alunos em risco entram só no cálculo de cada
     * personal e não são listados.
     */
    final class DesempenhoPersonais implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            var emRisco = secoes.analise().alunosEmRisco(secoes.periodo());
            secoes.personais(secoes.analise().personais(secoes.periodo(), emRisco));
        }
    }

    final class RiscoEvasao implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            secoes.indicador(IndicadorAcademia.ALUNOS_EM_RISCO);
            secoes.alunosEmRisco(secoes.analise().alunosEmRisco(secoes.periodo()));
        }
    }

    /** Só entram as metas que já têm algum período apurado até hoje. */
    final class MetasAcademia implements MontagemRelatorio {
        @Override
        public void montar(SecoesRelatorio secoes) {
            var analise = secoes.analise();
            var cumprimentos = new ArrayList<CumprimentoMeta>();
            for (var meta : secoes.metas()) {
                var apurado = meta.periodoApuradoAte(analise.getHoje());
                if (apurado.isEmpty()) {
                    continue;
                }
                var realizado = analise.valor(meta.getIndicador(), apurado.get());
                cumprimentos.add(meta.cumprimento(realizado));
                secoes.indicadorApurado(meta.getIndicador(), realizado);
            }
            secoes.cumprimentos(cumprimentos);
        }
    }
}
