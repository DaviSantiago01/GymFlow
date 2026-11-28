package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalTime;
import java.util.Locale;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.Armario;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.ArmarioRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.EventosMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.ReservaArmarioRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class ReservaArmarioStepDefinitions {
    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final ArmarioRepositorioMemoria armarios = new ArmarioRepositorioMemoria();
    private final ReservaArmarioRepositorioMemoria reservas = new ReservaArmarioRepositorioMemoria();
    private final EventosMemoria eventos = new EventosMemoria();
    private final ReservaArmarioServico servico = new ReservaArmarioServico(seguranca, reservas, alunos, armarios,
            RelogioMemoria.ACADEMIA, eventos);
    private RuntimeException recusa;

    @Dado("que o vestiário tem os armários {string} e {string}")
    public void armarios(String primeiro, String segundo) {
        for (var codigo : new String[] { primeiro, segundo }) {
            armarios.incluir(new Armario(new ArmarioCodigo(codigo), "Vestiário Principal", "Armário de tamanho padrão"));
        }
    }

    @Dado("que {string} e {string} são alunos da academia")
    public void alunos(String primeiro, String segundo) {
        alunos.incluir(new Aluno(Optional.empty(), primeiro, "Mariana Costa"));
        alunos.incluir(new Aluno(Optional.empty(), segundo, "Rafael Lima"));
    }

    @Dado("que {string} reservou o armário {string} em {word} às {word} por {int} horas")
    public void reservou(String aluno, String armario, String data, String hora, int duracao) {
        seguranca.autenticarAluno(aluno);
        servico.reservar(new ArmarioCodigo(armario), RelogioMemoria.data(data), LocalTime.parse(hora).getHour(), duracao);
    }

    @Quando("{string} reserva o armário {string} em {word} às {word} por {int} horas")
    public void reservar(String aluno, String armario, String data, String hora, int duracao) {
        tentar(() -> reservou(aluno, armario, data, hora, duracao));
    }

    @Dado("que {string} cancelou a sua reserva")
    public void cancelou(String aluno) {
        seguranca.autenticarAluno(aluno);
        servico.cancelar(reservaDe(aluno).getIdentificador().orElseThrow());
    }

    @Quando("{string} cancela a sua reserva")
    public void cancelar(String aluno) {
        tentar(() -> cancelou(aluno));
    }

    @Quando("{string} encerra o uso do armário")
    public void encerrar(String aluno) {
        seguranca.autenticarAluno(aluno);
        tentar(() -> servico.encerrar(reservaDe(aluno).getIdentificador().orElseThrow()));
    }

    @Quando("{string} tenta {word} a reserva de {string}")
    public void finalizarDeOutro(String aluno, String acao, String responsavel) {
        var reserva = reservaDe(responsavel).getIdentificador().orElseThrow();
        seguranca.autenticarAluno(aluno);
        tentar(() -> {
            if (acao.equals("cancelar")) servico.cancelar(reserva);
            else servico.encerrar(reserva);
        });
    }

    @Quando("as reservas vencidas são processadas")
    public void processarVencidas() {
        reservas.vencerTodas(RelogioMemoria.ACADEMIA.instant());
    }

    @Então("a reserva de {string} é confirmada para o armário {string} das {word} às {word}")
    public void confirmada(String aluno, String armario, String inicio, String termino) {
        var reserva = reservaDe(aluno);
        assertEquals(new ArmarioCodigo(armario), reserva.getArmario());
        assertEquals(inicio, RelogioMemoria.hora(reserva.getInicio()));
        assertEquals(termino, RelogioMemoria.hora(reserva.getTermino()));
        assertTrue(eventos.doTipo(ReservaArmarioConfirmada.class).stream()
                .anyMatch(e -> e.reserva().equals(reserva.getIdentificador().orElseThrow())));
    }

    @Então("a reserva de {string} está {string}")
    public void situacao(String aluno, String situacao) {
        assertEquals(SituacaoReserva.valueOf(situacao.toUpperCase(Locale.ROOT)), reservaDe(aluno).getSituacao());
    }

    @Então("a reserva de {string} está {string} com encerramento às {word}")
    public void finalizada(String aluno, String situacao, String hora) {
        situacao(aluno, situacao);
        assertEquals(hora, RelogioMemoria.hora(reservaDe(aluno).getEncerramento().orElseThrow()));
    }

    @Então("o armário {string} volta a ficar disponível")
    public void disponivel(String armario) {
        var codigo = new ArmarioCodigo(armario);
        assertTrue(reservas.todos().stream().noneMatch(r -> r.getArmario().equals(codigo) && r.getSituacao() == SituacaoReserva.ATIVA));
        assertTrue(eventos.doTipo(ReservaArmarioFinalizada.class).stream().anyMatch(e -> e.armario().equals(codigo)));
    }

    @Então("a reserva é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A operação deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
    }

    private ReservaArmario reservaDe(String usuario) {
        var aluno = alunos.buscarPorUsuario(usuario).getIdentificador().orElseThrow();
        return reservas.todos().stream().filter(r -> r.getAluno().equals(aluno)).reduce((primeira, segunda) -> segunda)
                .orElseThrow(() -> new AssertionError(usuario + " não tem reserva"));
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }
}
