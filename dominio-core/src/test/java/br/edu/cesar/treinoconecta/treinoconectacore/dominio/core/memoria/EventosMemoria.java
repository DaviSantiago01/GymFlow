package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.ArrayList;
import java.util.List;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.spi.IEventoDominioPublicador;

public final class EventosMemoria implements IEventoDominioPublicador {
    private final List<EventoDominio> publicados = new ArrayList<>();

    @Override
    public void publicar(EventoDominio evento) {
        publicados.add(evento);
    }

    public <E extends EventoDominio> List<E> doTipo(Class<E> tipo) {
        return publicados.stream().filter(tipo::isInstance).map(tipo::cast).toList();
    }
}
