package br.edu.cesar.treinoconecta.treinoconectacore.ui.backend.core.planodetreino;

import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.planodetreino.PlanoDeTreinoFormulario;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.PlanoDeTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.PlanoDeTreinoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoRecurso;

/**
 * Resposta da rota de alteração: o plano, as autorizações, os dados do formulário e se o personal autenticado é o
 * responsável pelo plano.
 */
public class PlanoDeTreinoAlteracaoRecurso extends AgregadoRecurso<PlanoDeTreino, PlanoDeTreinoAutorizacoes> {
    private final PlanoDeTreinoFormulario formulario;
    private final boolean gerenciavel;

    public PlanoDeTreinoAlteracaoRecurso(PlanoDeTreino agregado, PlanoDeTreinoAutorizacoes autorizacoes,
            PlanoDeTreinoFormulario formulario, boolean gerenciavel) {
        super(agregado, autorizacoes);
        this.formulario = Objects.requireNonNull(formulario);
        this.gerenciavel = gerenciavel;
    }

    public PlanoDeTreinoFormulario getFormulario() {
        return formulario;
    }

    public boolean isGerenciavel() {
        return gerenciavel;
    }
}
