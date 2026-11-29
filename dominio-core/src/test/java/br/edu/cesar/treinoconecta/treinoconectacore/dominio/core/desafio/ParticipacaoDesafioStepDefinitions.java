package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.DesafioRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.ProfissionalRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ClassificacaoProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Cref;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.DisponibilidadeProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.SituacaoProfissional;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class ParticipacaoDesafioStepDefinitions {
    private static final ProfissionalIdentificador INSTRUTORA = new ProfissionalIdentificador("1");

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final DesafioRepositorioMemoria desafios = new DesafioRepositorioMemoria();
    private final ProfissionalRepositorioMemoria profissionais = new ProfissionalRepositorioMemoria();
    private final DesafioServico servico = new DesafioServico(seguranca, desafios, alunos, profissionais, RelogioMemoria.ACADEMIA);
    private RuntimeException recusa;

    @Dado("que o gestor criou o desafio {string} de {word} de {word} a {word}")
    public void criou(String titulo, String indicador, String inicio, String fim) {
        profissionais.incluir(new Profissional(Optional.of(INSTRUTORA), "Juliana Alves", new Cpf("135.792.468-28"),
                new Cref("031245-G/PE"), "juliana.alves@academia.com.br", Set.of(ClassificacaoProfissional.PROFESSOR), List.of(),
                List.of(DisponibilidadeProfissional.nova(DayOfWeek.MONDAY, LocalTime.of(6, 0), LocalTime.of(14, 0))),
                SituacaoProfissional.ATIVO));
        alunos.incluir(new Aluno(Optional.empty(), "mariana", "Mariana Costa"));
        seguranca.autenticar("fernanda.lima", "ADMINISTRADOR");
        servico.criar(new DadosDesafio(titulo, IndicadorDesafio.valueOf(indicador),
                new VigenciaDesafio(RelogioMemoria.data(inicio), RelogioMemoria.data(fim))));
    }

    @Dado("que a instrutora registrou a avaliação inicial de {string} no desafio {string} com cintura de {word} cm")
    public void avaliacaoInicial(String usuario, String titulo, String cintura) {
        seguranca.autenticar("fernanda.lima", "ADMINISTRADOR");
        servico.registrarAvaliacao(desafio(titulo).identificador().orElseThrow(),
                alunos.buscarPorUsuario(usuario).getIdentificador().orElseThrow(), INSTRUTORA, TipoAvaliacaoDesafio.INICIAL,
                new BigDecimal("68.4"), new BigDecimal(cintura), new BigDecimal("27.5"));
    }

    @Dado("que {string} se inscreveu no desafio {string} com a meta de {word} de {word}")
    public void inscreveu(String usuario, String titulo, String indicador, String meta) {
        seguranca.autenticarAluno(usuario);
        servico.inscrever(desafio(titulo).identificador().orElseThrow(), indicador, new BigDecimal(meta));
    }

    @Quando("{string} se inscreve no desafio {string} com a meta de {word} de {word}")
    public void inscrever(String usuario, String titulo, String indicador, String meta) {
        try {
            inscreveu(usuario, titulo, indicador, meta);
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    @Então("{string} participa do desafio {string} com a meta de {word}")
    public void participa(String usuario, String titulo, String meta) {
        var inscricoes = desafios.inscricoes(desafio(titulo).identificador().orElseThrow());
        assertEquals(1, inscricoes.size());
        assertEquals(alunos.buscarPorUsuario(usuario).getIdentificador().orElseThrow(), inscricoes.getFirst().aluno());
        assertEquals(0, new BigDecimal(meta).compareTo(inscricoes.getFirst().meta()));
    }

    @Então("a inscrição no desafio é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A inscrição deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
    }

    private Desafio desafio(String titulo) {
        return desafios.todos().stream().filter(d -> d.titulo().equals(titulo)).findFirst().orElseThrow();
    }
}
