package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ordemmanutencao;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.MudancaAutomaticaSituacao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.SituacaoEquipamento;

/** F012, RN002: ao iniciar a ordem, o equipamento passa a constar em manutenção. */
final class InicioDeManutencao extends MudancaAutomaticaSituacao {

    @Override
    protected SituacaoEquipamento situacaoDestino() {
        return SituacaoEquipamento.EM_MANUTENCAO;
    }

    @Override
    protected String motivo() {
        return "Início de ordem de manutenção";
    }
}
