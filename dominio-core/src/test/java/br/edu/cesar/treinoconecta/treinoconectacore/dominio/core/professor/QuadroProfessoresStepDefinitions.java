package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.ProfessorRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ClassificacaoProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Cref;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.SituacaoProfissional;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class QuadroProfessoresStepDefinitions {
    private static final List<String> CPFS = List.of("529.982.247-25", "390.533.447-05", "314.159.265-90");

    private final ProfessorRepositorioMemoria professores = new ProfessorRepositorioMemoria();
    private final ProfessorServico servico = new ProfessorServico(new SegurancaMemoria(), professores);

    @Dado("que o profissional {string} tem o perfil {string} com a biografia {string}")
    public void perfil(String profissional, String nome, String biografia) {
        professores.incluir(new Professor(Optional.empty(), Optional.of(new ProfissionalIdentificador(profissional)), nome, "",
                biografia, false));
    }

    @Quando("o cadastro da equipe avisa que o profissional {string} se chama {string}")
    public void avisa(String profissional, String nome) {
        servico.sincronizarComProfissional(new ProfissionalIdentificador(profissional), nome);
    }

    @Quando("o quadro é sincronizado com a equipe {string}")
    public void sincronizar(String equipe) {
        servico.sincronizarQuadro(Arrays.stream(equipe.split(",")).map(String::strip).map(this::profissional).toList());
    }

    @Então("o quadro tem {int} perfil/perfis")
    public void quantidade(int quantidade) {
        assertEquals(quantidade, professores.todos().size());
    }

    @Então("o perfil do profissional {string} se chama {string}")
    public void nome(String profissional, String nome) {
        assertEquals(nome, perfilDe(profissional).nome());
    }

    @Então("o perfil do profissional {string} mantém a biografia {string}")
    public void biografia(String profissional, String biografia) {
        assertEquals(biografia, perfilDe(profissional).biografia());
    }

    private Professor perfilDe(String profissional) {
        return professores.buscarPorProfissional(new ProfissionalIdentificador(profissional)).orElseThrow();
    }

    private Profissional profissional(String item) {
        var partes = item.split(":");
        var numero = Integer.parseInt(partes[0]);
        return new Profissional(Optional.of(new ProfissionalIdentificador(partes[0])), partes[1], new Cpf(CPFS.get(numero - 1)),
                new Cref("%06d-G/PE".formatted(numero)), "equipe@academia.com", Set.of(ClassificacaoProfissional.PROFESSOR), List.of(), List.of(),
                SituacaoProfissional.ATIVO);
    }
}
