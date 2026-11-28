package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.Armario;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.spi.IArmarioRepositorio;

public final class ArmarioRepositorioMemoria extends RepositorioMemoria<ArmarioCodigo, Armario> implements IArmarioRepositorio {
    @Override
    protected Armario identificar(Armario armario, long numero) {
        return armario;
    }
}
