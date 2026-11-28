package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core;

import java.util.Objects;
import org.springframework.context.ApplicationEventPublisher;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.spi.IEventoDominioPublicador;

/** Repassa os eventos de domínio para o barramento de eventos do Spring. */
public final class EventoDominioPublicador implements IEventoDominioPublicador {
    private final ApplicationEventPublisher publicador;

    public EventoDominioPublicador(ApplicationEventPublisher publicador) {
        this.publicador = Objects.requireNonNull(publicador);
    }

    @Override
    public void publicar(EventoDominio evento) {
        publicador.publishEvent(Objects.requireNonNull(evento));
    }
}
