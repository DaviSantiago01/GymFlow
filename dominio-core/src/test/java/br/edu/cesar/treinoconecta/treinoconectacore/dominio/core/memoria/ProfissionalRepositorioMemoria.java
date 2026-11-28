package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Cref;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.spi.IProfissionalRepositorio;

/** Os cenários cadastram os profissionais já com identificador. */
public final class ProfissionalRepositorioMemoria extends RepositorioMemoria<ProfissionalIdentificador, Profissional>
        implements IProfissionalRepositorio {
    @Override
    protected Profissional identificar(Profissional profissional, long numero) {
        throw new IllegalArgumentException("Informe o identificador do profissional no cenário");
    }

    @Override
    public boolean existePorCpf(Cpf cpf, Optional<ProfissionalIdentificador> ignorado) {
        return registros.values().stream().anyMatch(p -> p.getCpf().equals(cpf) && !p.getIdentificador().equals(ignorado));
    }

    @Override
    public boolean existePorCref(Cref cref, Optional<ProfissionalIdentificador> ignorado) {
        return registros.values().stream().anyMatch(p -> p.getCref().equals(cref) && !p.getIdentificador().equals(ignorado));
    }

    @Override
    public List<Profissional> professoresAtivos() {
        return registros.values().stream().filter(p -> p.ativo() && p.professor())
                .sorted(Comparator.comparing(Profissional::getNome)).toList();
    }
}
