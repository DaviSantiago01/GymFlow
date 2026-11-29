package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.Treino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.TreinoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.spi.ITreinoRepositorio;

public final class TreinoRepositorioMemoria extends RepositorioMemoria<TreinoIdentificador, Treino> implements ITreinoRepositorio {
    @Override
    protected Treino identificar(Treino t, long numero) {
        return new Treino(Optional.of(new TreinoIdentificador(String.valueOf(numero))), t.aluno(), t.professor(), t.descricao(), t.inicio(),
                t.termino(), t.concluido(), t.demonstracao());
    }
}
