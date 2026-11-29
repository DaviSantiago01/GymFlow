package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoVinculosRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.EventosMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GestaoAlunosStepDefinitions {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final List<String> historico = new ArrayList<>();
    private final Set<AlunoIdentificador> comFrequencia = new HashSet<>();
    private final AlunoServico servico = new AlunoServico(seguranca, alunos, alunos, new VinculosEmMemoria(),
            (aluno, tipo, descricao, responsavel, instante) -> historico.add(aluno + "|" + descricao), RelogioMemoria.ACADEMIA,
            new EventosMemoria());
    private RuntimeException recusa;

    @Dado("que o gestor {string} está na gestão de alunos")
    public void gestor(String usuario) {
        seguranca.autenticar(usuario, "ADMINISTRADOR");
    }

    @Dado("que quem está usando o sistema é o aluno {string}")
    public void alunoAutenticado(String usuario) {
        seguranca.autenticarAluno(usuario);
    }

    @Dado("que a aluna {string} está cadastrada com o CPF {string} e o e-mail {string}")
    public void cadastrada(String nome, String cpf, String email) {
        servico.cadastrarPelaAdministracao(dados(nome, "12/08/1994", cpf, email, Optional.empty()), usuario(nome), "academia2026");
    }

    @Quando("o gestor cadastra {string} nascido em {word} com o CPF {string} e o e-mail {string}")
    public void cadastrar(String nome, String nascimento, String cpf, String email) {
        tentar(() -> servico.cadastrarPelaAdministracao(dados(nome, nascimento, cpf, email, Optional.empty()), usuario(nome),
                "academia2026"));
    }

    @Quando("o gestor cadastra {string} nascido em {word} com o CPF {string}, o e-mail {string} e a responsável {string} de CPF {string}")
    public void cadastrarMenor(String nome, String nascimento, String cpf, String email, String responsavel, String cpfResponsavel) {
        var legal = new ResponsavelLegal(responsavel, new Cpf(cpfResponsavel), "(81) 99876-5432");
        tentar(() -> servico.cadastrarPelaAdministracao(dados(nome, nascimento, cpf, email, Optional.of(legal)), usuario(nome),
                "academia2026"));
    }

    @Dado("que o gestor bloqueou {string} pelo motivo {string}")
    public void bloqueou(String nome, String motivo) {
        servico.bloquear(identificador(nome), motivo);
    }

    @Quando("o gestor bloqueia {string} pelo motivo {string}")
    public void bloquear(String nome, String motivo) {
        tentar(() -> bloqueou(nome, motivo));
    }

    @Dado("que {string} já tem frequência registrada na academia")
    public void frequencia(String nome) {
        comFrequencia.add(identificador(nome));
    }

    @Quando("o gestor exclui {string}")
    public void excluir(String nome) {
        tentar(() -> servico.remover(identificador(nome)));
    }

    @Então("{string} fica ativo no cadastro de alunos")
    public void ativo(String nome) {
        assertTrue(aluno(nome).orElseThrow().isAtivo());
    }

    @Então("{string} fica bloqueada")
    public void bloqueada(String nome) {
        assertTrue(aluno(nome).orElseThrow().bloqueado());
    }

    @Então("o histórico de {string} registra {string}")
    public void historico(String nome, String descricao) {
        assertTrue(historico.contains(identificador(nome) + "|" + descricao), "Histórico: " + historico);
    }

    @Então("{string} não aparece mais no cadastro")
    public void excluido(String nome) {
        assertTrue(aluno(nome).isEmpty());
    }

    @Então("{string} continua no cadastro, mas inativa")
    public void desativado(String nome) {
        assertFalse(aluno(nome).orElseThrow().isAtivo());
    }

    @Então("o cadastro do aluno é recusado com a mensagem {string}")
    public void recusado(String mensagem) {
        assertNotNull(recusa, "A operação deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
    }

    private DadosAluno dados(String nome, String nascimento, String cpf, String email, Optional<ResponsavelLegal> responsavel) {
        return new DadosAluno(nome, new Cpf(cpf), LocalDate.parse(nascimento, DATA), Optional.of(new Email(email)),
                "(81) 98765-4321", "Rua da Aurora, 120, Boa Vista, Recife", responsavel);
    }

    private static String usuario(String nome) {
        var semAcento = Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replace(' ', '.');
    }

    private Optional<Aluno> aluno(String nome) {
        return alunos.todos().stream().filter(a -> a.getNome().equals(nome)).findFirst();
    }

    private AlunoIdentificador identificador(String nome) {
        return aluno(nome).orElseThrow().getIdentificador().orElseThrow();
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    private final class VinculosEmMemoria implements IAlunoVinculosRepositorio {
        @Override
        public boolean possuiMatriculaAtiva(AlunoIdentificador aluno) {
            return false;
        }

        @Override
        public boolean possuiFrequencia(AlunoIdentificador aluno) {
            return comFrequencia.contains(aluno);
        }

        @Override
        public boolean possuiOutrosRegistros(AlunoIdentificador aluno) {
            return false;
        }
    }
}
