package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor.AvaliacaoProfessor;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor.AvaliacaoProfessorIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor.spi.IAvaliacaoProfessorRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.TreinoIdentificador;

public final class AvaliacaoProfessorRepositorioMemoria extends RepositorioMemoria<AvaliacaoProfessorIdentificador, AvaliacaoProfessor>
        implements IAvaliacaoProfessorRepositorio {
    /** Treinos que já receberam avaliação, mesmo que ela tenha sido excluída depois. */
    private final Set<TreinoIdentificador> avaliados = new HashSet<>();

    @Override
    protected AvaliacaoProfessor identificar(AvaliacaoProfessor a, long numero) {
        return new AvaliacaoProfessor(Optional.of(new AvaliacaoProfessorIdentificador(String.valueOf(numero))), a.aluno(), a.professor(),
                a.treino(), a.notas(), a.comentario(), a.criacao(), a.atualizacao());
    }

    @Override
    public boolean jaAvaliou(TreinoIdentificador treino) {
        return avaliados.contains(treino);
    }

    @Override
    public void registrarParticipacao(TreinoIdentificador treino) {
        avaliados.add(treino);
    }
}
