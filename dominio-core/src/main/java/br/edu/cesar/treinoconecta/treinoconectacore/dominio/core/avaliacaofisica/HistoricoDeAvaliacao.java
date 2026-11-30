package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import org.apache.commons.lang3.Validate;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ParametrosAcademia;
import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

/**
 * Avaliações válidas de um aluno, sempre em ordem cronológica.
 * <p>
 * Faz o papel de agregado do padrão Iterator: quem usa o histórico percorre as avaliações por
 * {@link #iterator()}, {@link #doMaisRecente()} ou {@link #comValorDe(IndicadorFisico)}, e o percurso fica por conta de
 * {@link PercursoDeAvaliacoes}.
 */
public record HistoricoDeAvaliacao(List<AvaliacaoFisica> avaliacoes) implements IObjetoValor, Iterable<AvaliacaoFisica> {
    public HistoricoDeAvaliacao {
        var validas = new ArrayList<AvaliacaoFisica>();
        for (var avaliacao : avaliacoes) {
            if (avaliacao.isValida()) {
                validas.add(avaliacao);
            }
        }
        validas.sort(Comparator.comparing(AvaliacaoFisica::getData));
        avaliacoes = List.copyOf(validas);
    }

    /** Da avaliação mais antiga para a mais recente. */
    @Override
    public Iterator<AvaliacaoFisica> iterator() {
        return new PercursoDeAvaliacoes(avaliacoes, false, Optional.empty());
    }

    /** Da avaliação mais recente para a mais antiga. */
    public Iterable<AvaliacaoFisica> doMaisRecente() {
        return () -> new PercursoDeAvaliacoes(avaliacoes, true, Optional.empty());
    }

    /** Só as avaliações que mediram o indicador, em ordem cronológica. */
    public Iterable<AvaliacaoFisica> comValorDe(IndicadorFisico indicador) {
        Objects.requireNonNull(indicador);
        return () -> new PercursoDeAvaliacoes(avaliacoes, false, Optional.of(indicador));
    }

    public boolean existeAvaliacao() {
        return !avaliacoes.isEmpty();
    }

    public AvaliacaoFisica buscarMaisRecente() {
        if (avaliacoes.isEmpty()) {
            throw new NoSuchElementException(AvaliacaoFisicaServico.SEM_AVALIACAO);
        }
        return avaliacoes.get(avaliacoes.size() - 1);
    }

    public boolean existeAvaliacaoCom(IndicadorFisico indicador) {
        return comValorDe(indicador).iterator().hasNext();
    }

    public AvaliacaoFisica buscarMaisRecenteCom(IndicadorFisico indicador) {
        Objects.requireNonNull(indicador);
        var percurso = new PercursoDeAvaliacoes(avaliacoes, true, Optional.of(indicador));
        if (percurso.hasNext()) {
            return percurso.next();
        }
        throw new NoSuchElementException(String.format(AvaliacaoFisicaServico.SEM_AVALIACAO_DO_INDICADOR_MODELO, indicador));
    }

    public boolean isMaisRecente(AvaliacaoFisica avaliacao) {
        Objects.requireNonNull(avaliacao);
        return existeAvaliacao() && buscarMaisRecente().getIdentificador().equals(avaliacao.getIdentificador());
    }

    public boolean existeAnteriorA(AvaliacaoFisica atual) {
        Objects.requireNonNull(atual);
        for (var avaliacao : this) {
            if (avaliacao.getData().isBefore(atual.getData())) {
                return true;
            }
        }
        return false;
    }

    /** A lista está em ordem cronológica: a última antes da data é a imediatamente anterior. */
    public AvaliacaoFisica buscarAnteriorA(AvaliacaoFisica atual) {
        Objects.requireNonNull(atual);
        // Vindo da mais recente, a primeira com data anterior é justamente a imediatamente anterior.
        for (var avaliacao : doMaisRecente()) {
            if (avaliacao.getData().isBefore(atual.getData())) {
                return avaliacao;
            }
        }
        throw new NoSuchElementException(AvaliacaoFisicaServico.SEM_AVALIACAO_ANTERIOR);
    }

    public List<PontoIndicador> pontos(IndicadorFisico indicador) {
        Objects.requireNonNull(indicador);
        var pontos = new ArrayList<PontoIndicador>();
        for (var avaliacao : comValorDe(indicador)) {
            pontos.add(new PontoIndicador(avaliacao.getData(), avaliacao.buscarValor(indicador)));
        }
        return pontos;
    }

    /** Variação entre o valor atual e o valor mais antigo das avaliações anteriores exigidas. */
    public Optional<BigDecimal> variacaoRecente(IndicadorFisico indicador) {
        var pontos = pontos(indicador);
        int anteriores = ParametrosAcademia.AVALIACOES_ANTERIORES_PARA_TENDENCIA;
        if (pontos.size() < anteriores + 1) {
            return Optional.empty();
        }
        var atual = pontos.get(pontos.size() - 1).valor();
        var base = pontos.get(pontos.size() - 1 - anteriores).valor();
        return Optional.of(ComparacaoIndicador.variacaoPercentual(base, atual));
    }

    public Optional<TendenciaIndicador> tendencia(IndicadorFisico indicador) {
        var variacao = variacaoRecente(indicador);
        if (variacao.isEmpty()) {
            return Optional.empty();
        }
        if (variacao.get().abs().compareTo(ParametrosAcademia.MARGEM_ESTABILIDADE_PERCENTUAL) <= 0) {
            return Optional.of(TendenciaIndicador.ESTAVEL);
        }
        return Optional.of(variacao.get().signum() > 0 ? TendenciaIndicador.AUMENTANDO : TendenciaIndicador.DIMINUINDO);
    }

    public Optional<InterpretacaoEvolucao> interpretacao(IndicadorFisico indicador) {
        var variacao = variacaoRecente(indicador);
        if (variacao.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(indicador.interpretar(variacao.get()));
    }

    public void validarNovaData(LocalDate data) {
        Objects.requireNonNull(data);
        if (existeAvaliacao()) {
            var recente = buscarMaisRecente();
            Validate.isTrue(data.isAfter(recente.getData()), AvaliacaoFisicaServico.DATA_FORA_DE_ORDEM_MODELO,
                    recente.getData());
        }
    }

    public void validarDataCorrigida(AvaliacaoFisica original, LocalDate novaData) {
        Objects.requireNonNull(original);
        Objects.requireNonNull(novaData);
        for (var avaliacao : avaliacoes) {
            if (!avaliacao.getIdentificador().equals(original.getIdentificador())) {
                boolean antesDaOriginal = avaliacao.getData().isBefore(original.getData());
                boolean ordemMantida = antesDaOriginal ? avaliacao.getData().isBefore(novaData)
                        : avaliacao.getData().isAfter(novaData);
                Validate.isTrue(ordemMantida, AvaliacaoFisicaServico.DATA_CORRIGIDA_FORA_DE_ORDEM);
            }
        }
    }
}
