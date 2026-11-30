package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import java.util.Objects;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;

/** Inscrição de um aluno em uma aula, usada para avisar os ouvintes quando ela é cancelada. */
public record InscricaoAula(AulaIdentificador aula, AlunoIdentificador aluno) {
    public InscricaoAula {
        Objects.requireNonNull(aula);
        Objects.requireNonNull(aluno);
    }
}
