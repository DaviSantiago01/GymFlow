package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor;

import java.util.Objects;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalCadastrado;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalEditado;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.spi.IProfissionalRepositorio;

/**
 * Entrega ao domínio os eventos do cadastro da equipe (F008). A regra de manter o quadro de professores (F017)
 * alinhado à equipe fica em {@link ProfessorServico}; aqui só se liga o evento ao serviço.
 */
@Component
public class QuadroProfessoresSincronizador {
    private final ProfessorServico quadro;
    private final IProfissionalRepositorio profissionais;

    public QuadroProfessoresSincronizador(ProfessorServico quadro, IProfissionalRepositorio profissionais) {
        this.quadro = Objects.requireNonNull(quadro);
        this.profissionais = Objects.requireNonNull(profissionais);
    }

    /** Cobre profissionais gravados por carga direta no banco, que não passaram pelo cadastro. */
    @EventListener(ApplicationReadyEvent.class)
    @Order(Ordered.HIGHEST_PRECEDENCE)
    @Transactional
    public void sincronizarTodos() {
        quadro.sincronizarQuadro(profissionais.todos());
    }

    @EventListener
    public void aoCadastrar(ProfissionalCadastrado evento) {
        quadro.sincronizarComProfissional(evento.profissional(), evento.nome());
    }

    @EventListener
    public void aoEditar(ProfissionalEditado evento) {
        quadro.sincronizarComProfissional(evento.profissional(), evento.nome());
    }
}
