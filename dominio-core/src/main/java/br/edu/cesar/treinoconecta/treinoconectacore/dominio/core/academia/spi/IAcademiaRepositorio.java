package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.spi;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.Academia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.AcademiaIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAcademiaRepositorio extends IAgregadoRepositorio<AcademiaIdentificador, Academia> {
}
