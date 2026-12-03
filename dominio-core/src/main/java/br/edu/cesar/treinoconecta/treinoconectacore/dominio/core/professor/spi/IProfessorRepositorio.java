package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.spi;

import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
public interface IProfessorRepositorio extends IAgregadoRepositorio<ProfessorIdentificador,Professor> {
    Optional<Professor> buscarPorProfissional(ProfissionalIdentificador profissional);
}
