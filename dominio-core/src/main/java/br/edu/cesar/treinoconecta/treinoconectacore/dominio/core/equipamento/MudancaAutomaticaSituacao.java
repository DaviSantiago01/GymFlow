package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento;

import java.util.Objects;
import java.util.Optional;

/**
 * Padrão Template Method.
 * <p>
 * Algumas operações mudam a situação do equipamento sem que o gestor peça: um problema grave interdita o aparelho
 * (F011) e o início de uma ordem de manutenção o coloca em manutenção (F012). O roteiro é sempre o mesmo: decidir se a
 * mudança se aplica, evitar registro repetido quando o equipamento já está na situação de destino e gravar a mudança
 * no histórico com o motivo. As subclasses só dizem qual é o destino, qual é o motivo e, se quiserem, quando a mudança
 * deve acontecer.
 */
public abstract class MudancaAutomaticaSituacao {

    /** Método-modelo: a sequência é fixa e não pode ser sobrescrita. */
    public final boolean aplicar(EquipamentoServico operacao, Equipamento equipamento) {
        Objects.requireNonNull(operacao);
        Objects.requireNonNull(equipamento);
        if (!deveAplicar(equipamento)) {
            return false;
        }
        var destino = situacaoDestino();
        if (equipamento.situacao() == destino) {
            return false;
        }
        operacao.registrarMudanca(equipamento, equipamento.mudar(equipamento.area(), destino), operacao.hoje(),
                Optional.empty(), Optional.of(motivo()));
        return true;
    }

    /** Gancho opcional. Por padrão a mudança sempre se aplica. */
    protected boolean deveAplicar(Equipamento equipamento) {
        return true;
    }

    protected abstract SituacaoEquipamento situacaoDestino();

    /** Texto gravado como observação no histórico do equipamento. */
    protected abstract String motivo();
}
