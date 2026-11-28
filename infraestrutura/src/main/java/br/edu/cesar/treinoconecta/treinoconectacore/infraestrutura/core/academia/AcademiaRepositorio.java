package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.academia;

import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.Academia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.AcademiaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.spi.IAcademiaRepositorio;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

public final class AcademiaRepositorio extends AgregadoRepositorioAbstrato<AcademiaIdentificador, Academia, Long, AcademiaJpa>
        implements IAcademiaRepositorio {
    public AcademiaRepositorio(IAcademiaRepositorioJpa jpa) {
        super(jpa, "Academia %s inexistente");
    }

    @Override
    protected Long paraIdentificadorJpa(AcademiaIdentificador identificador) {
        return Long.valueOf(identificador.toString());
    }

    @Override
    protected AcademiaJpa paraJpa(Academia academia) {
        return new AcademiaJpa(academia.getIdentificador().map(id -> Long.valueOf(id.toString())).orElse(null), academia.nome());
    }

    @Override
    protected Academia paraAgregado(AcademiaJpa jpa) {
        return new Academia(Optional.of(new AcademiaIdentificador(jpa.getIdentificador().toString())), jpa.getNome());
    }
}
