package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AulaRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.ProfissionalRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ClassificacaoProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Cref;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.DisponibilidadeProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.SituacaoProfissional;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class AgendaAulasStepDefinitions {
    private static final ProfissionalIdentificador CARLOS = new ProfissionalIdentificador("1");

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final AulaRepositorioMemoria aulas = new AulaRepositorioMemoria();
    private final ProfissionalRepositorioMemoria profissionais = new ProfissionalRepositorioMemoria();
    private final AulaServico servico = new AulaServico(seguranca, aulas, alunos, profissionais, RelogioMemoria.ACADEMIA);
    private RuntimeException recusa;

    @Dado("que o professor {string} está ativo para dar aulas")
    public void professor(String nome) {
        profissionais.incluir(new Profissional(Optional.of(CARLOS), nome, new Cpf("314.159.265-90"), new Cref("045812-G/PE"),
                "carlos.lima@academia.com.br", Set.of(ClassificacaoProfissional.PROFESSOR),
                List.of(new Especialidade("Funcional"), new Especialidade("Pilates")),
                List.of(DisponibilidadeProfissional.nova(DayOfWeek.THURSDAY, LocalTime.of(6, 0), LocalTime.of(22, 0))),
                SituacaoProfissional.ATIVO));
        alunos.incluir(new Aluno(Optional.empty(), "mariana", "Mariana Costa"));
        alunos.incluir(new Aluno(Optional.empty(), "rafael", "Rafael Lima"));
    }

    @Dado("que a aula {string} de {word} das {word} às {word} já está agendada com {int} vagas")
    public void agendada(String titulo, String data, String inicio, String fim, int vagas) {
        agendadaNa(titulo, "Funcional", data, inicio, fim, vagas);
    }

    private void agendadaNa(String titulo, String modalidade, String data, String inicio, String fim, int vagas) {
        seguranca.autenticar("fernanda.lima", "ADMINISTRADOR");
        servico.cadastrar(new DadosAula(titulo, modalidade, Optional.empty(), RelogioMemoria.data(data),
                new PeriodoAula(LocalTime.parse(inicio), LocalTime.parse(fim)), vagas, CARLOS));
    }

    @Quando("o gestor agenda a aula {string} de {word} das {word} às {word} com {int} vagas")
    public void agendar(String titulo, String data, String inicio, String fim, int vagas) {
        tentar(() -> agendada(titulo, data, inicio, fim, vagas));
    }

    @Quando("o gestor agenda a aula {string} na modalidade {string} de {word} das {word} às {word} com {int} vagas")
    public void agendarNa(String titulo, String modalidade, String data, String inicio, String fim, int vagas) {
        tentar(() -> agendadaNa(titulo, modalidade, data, inicio, fim, vagas));
    }

    @Dado("que o professor {string} foi inativado")
    public void inativado(String nome) {
        var professor = profissionais.buscarPorIdentificador(CARLOS);
        assertEquals(nome, professor.getNome());
        profissionais.alterar(professor.inativar(false));
    }

    @Dado("que {string} se inscreveu na aula {string}")
    public void inscreveu(String usuario, String titulo) {
        seguranca.autenticarAluno(usuario);
        servico.inscrever(aula(titulo).identificador().orElseThrow());
    }

    @Quando("{string} se inscreve na aula {string}")
    public void inscrever(String usuario, String titulo) {
        tentar(() -> inscreveu(usuario, titulo));
    }

    @Quando("o gestor cancela a aula {string}")
    public void cancelar(String titulo) {
        seguranca.autenticar("fernanda.lima", "ADMINISTRADOR");
        tentar(() -> servico.cancelar(aula(titulo).identificador().orElseThrow()));
    }

    @Então("a aula {string} fica aberta com {int} vagas")
    public void aberta(String titulo, int vagas) {
        var aula = aula(titulo);
        assertEquals(SituacaoAula.ABERTA, aula.situacao());
        assertEquals(vagas, aula.limite());
    }

    @Então("a aula {string} tem {int} aluno(s) inscrito(s)")
    public void inscritos(String titulo, int quantidade) {
        assertEquals(quantidade, aulas.contarInscritos(aula(titulo).identificador().orElseThrow()));
    }

    @Então("a aula {string} fica cancelada e sem inscrições ativas")
    public void cancelada(String titulo) {
        var aula = aula(titulo);
        assertEquals(SituacaoAula.CANCELADA, aula.situacao());
        assertTrue(aulas.inscricoes(aula.identificador().orElseThrow()).stream().noneMatch(AulaRepositorioMemoria.Inscricao::ativa));
    }

    @Então("a operação na aula é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A operação deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
    }

    private Aula aula(String titulo) {
        return aulas.todos().stream().filter(a -> a.titulo().equals(titulo)).findFirst().orElseThrow();
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }
}
