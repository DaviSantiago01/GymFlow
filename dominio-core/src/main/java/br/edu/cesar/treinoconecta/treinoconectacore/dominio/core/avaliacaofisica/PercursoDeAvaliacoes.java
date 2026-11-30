package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Padrão Iterator: iterador concreto.
 * <p>
 * Percorre as avaliações do {@link HistoricoDeAvaliacao} sem expor a lista interna. Pode andar da mais antiga para a
 * mais recente ou ao contrário, e pode pular as avaliações que não mediram um indicador. Com isso as regras de
 * comparação e de evolução (F004, RN006 e RN007) deixam de repetir laços com índice.
 */
final class PercursoDeAvaliacoes implements Iterator<AvaliacaoFisica> {
    private final List<AvaliacaoFisica> avaliacoes;
    private final boolean doMaisRecente;
    private final Optional<IndicadorFisico> indicador;
    private int posicao;
    private Optional<AvaliacaoFisica> proxima = Optional.empty();

    PercursoDeAvaliacoes(List<AvaliacaoFisica> avaliacoes, boolean doMaisRecente, Optional<IndicadorFisico> indicador) {
        this.avaliacoes = Objects.requireNonNull(avaliacoes);
        this.doMaisRecente = doMaisRecente;
        this.indicador = Objects.requireNonNull(indicador);
        this.posicao = doMaisRecente ? avaliacoes.size() - 1 : 0;
    }

    @Override
    public boolean hasNext() {
        while (proxima.isEmpty() && posicao >= 0 && posicao < avaliacoes.size()) {
            var candidata = avaliacoes.get(posicao);
            posicao += doMaisRecente ? -1 : 1;
            if (indicador.isEmpty() || candidata.existeValor(indicador.get())) {
                proxima = Optional.of(candidata);
            }
        }
        return proxima.isPresent();
    }

    @Override
    public AvaliacaoFisica next() {
        if (!hasNext()) {
            throw new NoSuchElementException("Não há mais avaliações neste percurso");
        }
        var atual = proxima.orElseThrow();
        proxima = Optional.empty();
        return atual;
    }
}
