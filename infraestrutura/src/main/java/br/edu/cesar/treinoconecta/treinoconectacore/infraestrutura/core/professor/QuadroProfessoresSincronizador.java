package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor;

import java.util.Objects;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.Professor;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.spi.IProfessorRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalCadastrado;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalEditado;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;

/**
 * Mantém o quadro de professores (F017) alinhado ao cadastro da equipe (F008): todo profissional tem um perfil
 * avaliável, com o mesmo nome. Reage aos eventos do cadastro e, ao iniciar, cobre profissionais gravados por carga
 * direta no banco.
 */
@Component
public class QuadroProfessoresSincronizador {
    private final JdbcTemplate banco;
    private final IProfessorRepositorio professores;

    public QuadroProfessoresSincronizador(JdbcTemplate banco, IProfessorRepositorio professores) {
        this.banco = Objects.requireNonNull(banco);
        this.professores = Objects.requireNonNull(professores);
    }

    @EventListener(ApplicationReadyEvent.class)
    @Order(Ordered.HIGHEST_PRECEDENCE)
    public void sincronizarTodos() {
        banco.update("insert into PRO_PROFESSOR(PRO_NOME,PRO_ESPECIALIDADE,PRO_BIOGRAFIA,PRO_DEMONSTRACAO,PRF_ID) "
                + "select f.PRF_NOME,'','',false,f.PRF_ID from PRF_PROFISSIONAL f "
                + "where not exists (select 1 from PRO_PROFESSOR p where p.PRF_ID=f.PRF_ID)");
        banco.update("update PRO_PROFESSOR p set PRO_NOME=(select f.PRF_NOME from PRF_PROFISSIONAL f where f.PRF_ID=p.PRF_ID) "
                + "where exists (select 1 from PRF_PROFISSIONAL f where f.PRF_ID=p.PRF_ID and f.PRF_NOME<>p.PRO_NOME)");
    }

    @EventListener
    public void aoCadastrar(ProfissionalCadastrado evento) {
        sincronizar(evento.profissional(), evento.nome());
    }

    @EventListener
    public void aoEditar(ProfissionalEditado evento) {
        sincronizar(evento.profissional(), evento.nome());
    }

    private void sincronizar(ProfissionalIdentificador profissional, String nome) {
        professores.buscarPorProfissional(profissional).ifPresentOrElse(perfil -> {
            if (!perfil.nome().equals(nome))
                professores.alterar(new Professor(perfil.identificador(), perfil.profissional(), nome, perfil.especialidade(),
                        perfil.biografia(), perfil.demonstracao()));
        }, () -> professores.incluir(Professor.perfilDe(profissional, nome)));
    }
}
