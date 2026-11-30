package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import java.time.OffsetDateTime;
import java.util.Objects;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.spi.IAulaRepositorio;

/** Observador concreto: aula cancelada não pode deixar inscrição ativa para trás. */
final class CancelamentoDasInscricoes implements OuvinteAula {
    private final IAulaRepositorio aulas;

    CancelamentoDasInscricoes(IAulaRepositorio aulas) {
        this.aulas = Objects.requireNonNull(aulas);
    }

    @Override
    public void aulaCancelada(AulaIdentificador identificador, Aula aula, OffsetDateTime instante) {
        aulas.cancelarInscritos(identificador, aula.titulo(), instante);
    }
}
