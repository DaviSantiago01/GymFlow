package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoVinculosRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.EventosMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class ContaAlunoStepDefinitions {
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final EventosMemoria eventos = new EventosMemoria();
    private final AlunoServico servico = new AlunoServico(new SegurancaMemoria(), alunos, alunos, new SemVinculos(),
            (aluno, tipo, descricao, responsavel, instante) -> { }, RelogioMemoria.ACADEMIA, eventos);
    private RuntimeException recusa;

    @Dado("que já existe a conta de aluno {string}")
    public void contaExistente(String usuario) {
        alunos.incluir(new Aluno(Optional.empty(), usuario, "Mariana Costa"));
    }

    @Quando("o visitante {string} cria a conta {string} com a senha {string} e a confirmação {string}")
    public void criarConta(String nome, String usuario, String senha, String confirmacao) {
        try {
            servico.cadastrar(nome, usuario, senha, confirmacao);
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    @Então("a conta de aluno {string} passa a existir em nome de {string}")
    public void contaCriada(String usuario, String nome) {
        var aluno = alunos.buscarPorUsuario(usuario);
        assertEquals(nome, aluno.getNome());
        assertTrue(aluno.isAtivo());
        var criada = eventos.doTipo(ContaAlunoCriada.class);
        assertEquals(1, criada.size());
        assertEquals(aluno.getIdentificador().orElseThrow(), criada.getFirst().aluno());
    }

    @Então("o aluno {string} já pode entrar com a senha cadastrada")
    public void credencialCriada(String usuario) {
        assertTrue(alunos.possuiCredencial(usuario));
    }

    @Então("a criação da conta é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A conta deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
        assertTrue(eventos.doTipo(ContaAlunoCriada.class).isEmpty());
    }

    @Então("a conta de aluno {string} não existe")
    public void contaInexistente(String usuario) {
        assertFalse(alunos.existePorUsuario(usuario));
        assertFalse(alunos.possuiCredencial(usuario));
    }

    /** No cadastro público ainda não existem matrículas nem frequência. */
    private static final class SemVinculos implements IAlunoVinculosRepositorio {
        @Override
        public boolean possuiMatriculaAtiva(AlunoIdentificador aluno) {
            return false;
        }

        @Override
        public boolean possuiFrequencia(AlunoIdentificador aluno) {
            return false;
        }

        @Override
        public boolean possuiOutrosRegistros(AlunoIdentificador aluno) {
            return false;
        }
    }
}
