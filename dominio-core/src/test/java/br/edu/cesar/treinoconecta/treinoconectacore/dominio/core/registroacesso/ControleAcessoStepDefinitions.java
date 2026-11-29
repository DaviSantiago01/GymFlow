package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.registroacesso;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.AcademiaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.AdesaoPlano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.spi.IAdesaoPlanoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade.spi.IMensalidadeRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.Plano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.PlanoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.SituacaoPlano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.registroacesso.spi.IRegistroAcessoRepositorio;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

/** Recepção registrando acessos pelo RegistroAcessoServico; matrícula e mensalidades vêm dos repositórios simulados. */
public class ControleAcessoStepDefinitions {
    private static final Plano MENSAL = new Plano(Optional.of(new PlanoIdentificador("1")), "Mensal", new BigDecimal("129.90"), 1,
            SituacaoPlano.ATIVO);

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final AcessosEmMemoria acessos = new AcessosEmMemoria();
    private final IAdesaoPlanoRepositorio adesoes = mock(IAdesaoPlanoRepositorio.class);
    private final IMensalidadeRepositorio mensalidades = mock(IMensalidadeRepositorio.class);
    private RegistroAcessoServico servico;
    private RuntimeException recusa;

    @Dado("que a academia funciona das {word} às {word}, comporta {int} alunos ao mesmo tempo e permite {int} horas de permanência")
    public void parametros(String abertura, String fechamento, int capacidade, int horas) {
        var parametros = new ParametrosAcesso(capacidade, Duration.ofHours(horas), LocalTime.parse(abertura), LocalTime.parse(fechamento));
        servico = new RegistroAcessoServico(seguranca, acessos, alunos, adesoes, mensalidades, parametros, RelogioMemoria.ACADEMIA);
    }

    @Dado("que a recepção {string} está registrando os acessos")
    public void recepcao(String usuario) {
        seguranca.autenticar(usuario, "ADMINISTRADOR");
    }

    @Dado("que {string} tem matrícula ativa e mensalidades em dia")
    public void matriculado(String nome) {
        var aluno = cadastrar(nome);
        when(adesoes.buscarAtivaDoAluno(aluno)).thenReturn(Optional.of(AdesaoPlano.aderir(aluno, MENSAL, LocalDate.of(2026, 9, 1))));
    }

    @Dado("que {string} está cadastrado sem matrícula ativa")
    public void semMatricula(String nome) {
        cadastrar(nome);
    }

    @Dado("que {string} tem mensalidade em atraso")
    public void atrasada(String nome) {
        when(mensalidades.existeAtrasadaDoAluno(eq(identificador(nome)), any())).thenReturn(true);
    }

    @Dado("que {string} foi bloqueada pelo motivo {string}")
    public void bloqueada(String nome, String motivo) {
        var aluno = alunos.buscarPorIdentificador(identificador(nome));
        alunos.alterar(aluno.bloquear(motivo, RelogioMemoria.ACADEMIA.instant()));
    }

    @Dado("que a entrada de {string} já foi registrada")
    public void entrou(String nome) {
        servico.registrarEntrada(identificador(nome));
    }

    @Dado("que {string}, {string} e {string} já estão treinando na academia")
    public void lotada(String primeiro, String segundo, String terceiro) {
        for (var nome : List.of(primeiro, segundo, terceiro)) {
            matriculado(nome);
            entrou(nome);
        }
    }

    @Quando("a recepção registra a entrada de {string}")
    public void registrarEntrada(String nome) {
        tentar(() -> entrou(nome));
    }

    @Quando("a recepção registra a saída de {string}")
    public void registrarSaida(String nome) {
        tentar(() -> servico.registrarSaida(identificador(nome)));
    }

    @Então("{string} consta como presente desde {word}")
    public void presente(String nome, String hora) {
        var registro = ultimo(nome);
        assertTrue(registro.aberto());
        assertEquals(hora, RelogioMemoria.hora(registro.getEntrada()));
    }

    @Então("a permanência de {string} fica registrada das {word} às {word}")
    public void permanencia(String nome, String entrada, String saida) {
        var registro = ultimo(nome);
        assertEquals(entrada, RelogioMemoria.hora(registro.getEntrada()));
        assertEquals(saida, RelogioMemoria.hora(registro.getSaida().orElseThrow()));
    }

    @Então("a permanência de {string} fica marcada para verificação")
    public void verificacao(String nome) {
        assertTrue(ultimo(nome).isVerificar());
    }

    @Então("o acesso é negado com a mensagem {string}")
    public void negado(String mensagem) {
        assertNotNull(recusa, "O acesso deveria ter sido negado");
        assertEquals(mensagem, recusa.getMessage());
    }

    private AlunoIdentificador cadastrar(String nome) {
        var usuario = nome.toLowerCase().replace(' ', '.');
        return alunos.incluir(new Aluno(Optional.empty(), usuario, nome, new AcademiaIdentificador("1"))).getIdentificador().orElseThrow();
    }

    private AlunoIdentificador identificador(String nome) {
        return alunos.todos().stream().filter(a -> a.getNome().equals(nome)).findFirst().orElseThrow().getIdentificador().orElseThrow();
    }

    private RegistroAcesso ultimo(String nome) {
        var aluno = identificador(nome);
        return acessos.todos().stream().filter(r -> r.getAluno().equals(aluno)).reduce((a, b) -> b).orElseThrow();
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }

    private final class AcessosEmMemoria extends RepositorioMemoria<RegistroAcessoIdentificador, RegistroAcesso>
            implements IRegistroAcessoRepositorio {
        @Override
        protected RegistroAcesso identificar(RegistroAcesso r, long numero) {
            return new RegistroAcesso(Optional.of(new RegistroAcessoIdentificador(String.valueOf(numero))), r.getAluno(), r.getEntrada(),
                    r.getSaida(), r.isVerificar());
        }

        @Override
        public Optional<RegistroAcesso> bloquearAbertoDoAluno(AlunoIdentificador aluno) {
            return registros.values().stream().filter(r -> r.getAluno().equals(aluno) && r.aberto()).findFirst();
        }

        @Override
        public long contarPresentesComBloqueio(AcademiaIdentificador academia) {
            return registros.values().stream().filter(RegistroAcesso::aberto)
                    .filter(r -> alunos.buscarPorIdentificador(r.getAluno()).getAcademia().equals(academia)).count();
        }
    }
}
