package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.problemaequipamento;

import java.util.Objects;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.Equipamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.MudancaAutomaticaSituacao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.SituacaoEquipamento;

/** F011, RN002: um problema que exige interdição tira o equipamento de uso. */
final class InterdicaoPorProblema extends MudancaAutomaticaSituacao {
    private final DadosProblema dados;

    InterdicaoPorProblema(DadosProblema dados) {
        this.dados = Objects.requireNonNull(dados);
    }

    @Override
    protected boolean deveAplicar(Equipamento equipamento) {
        return dados.exigeInterdicao();
    }

    @Override
    protected SituacaoEquipamento situacaoDestino() {
        return SituacaoEquipamento.INTERDITADO;
    }

    @Override
    protected String motivo() {
        return "Interdição por problema de segurança";
    }
}
