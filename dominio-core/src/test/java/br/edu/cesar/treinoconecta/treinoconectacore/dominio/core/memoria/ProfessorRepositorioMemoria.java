package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.Objects;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.Professor;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.spi.IProfessorRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;

public final class ProfessorRepositorioMemoria extends RepositorioMemoria<ProfessorIdentificador, Professor>
        implements IProfessorRepositorio {
    @Override
    protected Professor identificar(Professor p, long numero) {
        return new Professor(Optional.of(new ProfessorIdentificador(String.valueOf(numero))), p.profissional(), p.nome(),
                p.especialidade(), p.biografia(), p.demonstracao());
    }

    @Override
    public Optional<Professor> buscarPorProfissional(ProfissionalIdentificador profissional) {
        Objects.requireNonNull(profissional);
        return registros.values().stream().filter(p -> p.profissional().equals(Optional.of(profissional))).findFirst();
    }
}
