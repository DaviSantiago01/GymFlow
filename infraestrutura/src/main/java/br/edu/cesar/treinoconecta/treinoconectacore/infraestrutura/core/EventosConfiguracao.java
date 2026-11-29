package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.EventoDominio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.spi.IEventoDominioPublicador;

@Configuration
public class EventosConfiguracao {
    private static final Logger LOG = LoggerFactory.getLogger(EventosConfiguracao.class);

    @Bean
    IEventoDominioPublicador eventoDominioPublicador(ApplicationEventPublisher publicador) {
        return new EventoDominioPublicador(publicador);
    }

    @EventListener
    void registrar(EventoDominio evento) {
        LOG.info("Evento de domínio: {}", evento);
    }
}
