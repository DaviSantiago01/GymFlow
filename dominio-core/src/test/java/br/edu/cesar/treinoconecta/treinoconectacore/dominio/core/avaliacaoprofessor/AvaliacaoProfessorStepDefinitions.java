package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AvaliacaoProfessorRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.EventosMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.TreinoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.Treino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.TreinoIdentificador;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class AvaliacaoProfessorStepDefinitions {
    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final TreinoRepositorioMemoria treinos = new TreinoRepositorioMemoria();
    private final AvaliacaoProfessorRepositorioMemoria avaliacoes = new AvaliacaoProfessorRepositorioMemoria();
    private final EventosMemoria eventos = new EventosMemoria();
    private final AvaliacaoProfessorServico servico = new AvaliacaoProfessorServico(seguranca, avaliacoes, alunos, treinos,
            RelogioMemoria.ACADEMIA, eventos);
    private final Map<String, TreinoIdentificador> treinosPorNome = new HashMap<>();
    private final Map<String, ProfessorIdentificador> professores = new HashMap<>();
    private RuntimeException recusa;

    @Dado("que {string} e {string} treinam na academia")
    public void alunos(String primeiro, String segundo) {
        alunos.incluir(new Aluno(Optional.empty(), primeiro, "Mariana Costa"));
        alunos.incluir(new Aluno(Optional.empty(), segundo, "Rafael Lima"));
    }

    @Dado("que {string} concluiu o treino {string} com o professor {string} em {word} das {word} às {word}")
    public void treinoConcluido(String aluno, String treino, String professor, String data, String inicio, String termino) {
        registrarTreino(aluno, treino, professor, data, inicio, termino, true);
    }

    @Dado("que {string} tem o treino {string} com o professor {string} agendado para {word} das {word} às {word}")
    public void treinoAgendado(String aluno, String treino, String professor, String data, String inicio, String termino) {
        registrarTreino(aluno, treino, professor, data, inicio, termino, false);
    }

    @Dado("que {string} avaliou o treino {string} com as notas {int}, {int}, {int}, {int} e {int}")
    public void avaliou(String aluno, String treino, int auxilio, int pontualidade, int postura, int didatica, int adequacao) {
        seguranca.autenticarAluno(aluno);
        servico.avaliar(treinosPorNome.get(treino), new NotasAvaliacao(auxilio, pontualidade, postura, didatica, adequacao), Optional.empty());
    }

    @Quando("{string} avalia o treino {string} com as notas {int}, {int}, {int}, {int} e {int}")
    public void avaliar(String aluno, String treino, int auxilio, int pontualidade, int postura, int didatica, int adequacao) {
        avaliarComComentario(aluno, treino, auxilio, pontualidade, postura, didatica, adequacao, null);
    }

    @Quando("{string} avalia o treino {string} com as notas {int}, {int}, {int}, {int} e {int} e o comentário {string}")
    public void avaliarComComentario(String aluno, String treino, int auxilio, int pontualidade, int postura, int didatica,
            int adequacao, String comentario) {
        seguranca.autenticarAluno(aluno);
        tentar(() -> servico.avaliar(treinosPorNome.get(treino), new NotasAvaliacao(auxilio, pontualidade, postura, didatica, adequacao),
                Optional.ofNullable(comentario)));
    }

    @Quando("{string} avalia o treino {string} com as notas {int}, {int}, {int}, {int} e {int} e um comentário de {int} caracteres")
    public void avaliarComComentarioLongo(String aluno, String treino, int auxilio, int pontualidade, int postura, int didatica,
            int adequacao, int tamanho) {
        avaliarComComentario(aluno, treino, auxilio, pontualidade, postura, didatica, adequacao, "a".repeat(tamanho));
    }

    @Quando("{string} altera a sua avaliação para as notas {int}, {int}, {int}, {int} e {int}")
    public void alterar(String aluno, int auxilio, int pontualidade, int postura, int didatica, int adequacao) {
        var atual = avaliacaoDe(aluno);
        seguranca.autenticarAluno(aluno);
        tentar(() -> servico.editar(atual.identificador().orElseThrow(),
                new NotasAvaliacao(auxilio, pontualidade, postura, didatica, adequacao), atual.comentario()));
    }

    @Dado("que {string} excluiu a sua avaliação")
    public void excluiu(String aluno) {
        var atual = avaliacaoDe(aluno);
        seguranca.autenticarAluno(aluno);
        servico.remover(atual.identificador().orElseThrow());
    }

    @Quando("{string} exclui a sua avaliação")
    public void excluir(String aluno) {
        tentar(() -> excluiu(aluno));
    }

    @Quando("{string} tenta {word} a avaliação de {string}")
    public void modificarDeOutro(String aluno, String acao, String autor) {
        var avaliacao = avaliacaoDe(autor);
        seguranca.autenticarAluno(aluno);
        tentar(() -> {
            if (acao.equals("excluir")) servico.remover(avaliacao.identificador().orElseThrow());
            else servico.editar(avaliacao.identificador().orElseThrow(), new NotasAvaliacao(0, 0, 0, 0, 0), Optional.empty());
        });
    }

    @Então("a avaliação de {string} para o professor {string} fica registrada com média {word}")
    public void registrada(String aluno, String professor, String media) {
        var avaliacao = avaliacaoDe(aluno);
        assertEquals(professores.get(professor), avaliacao.professor());
        assertEquals(Double.parseDouble(media.replace(',', '.')), avaliacao.notas().media(), 0.001);
        assertTrue(eventos.doTipo(AvaliacaoProfessorRegistrada.class).stream()
                .anyMatch(e -> e.avaliacao().equals(avaliacao.identificador().orElseThrow())));
    }

    @Então("a avaliação de {string} guarda o comentário {string}")
    public void comentario(String aluno, String comentario) {
        assertEquals(Optional.of(comentario), avaliacaoDe(aluno).comentario());
    }

    @Então("a avaliação de {string} fica sem comentário")
    public void semComentario(String aluno) {
        assertTrue(avaliacaoDe(aluno).comentario().isEmpty());
    }

    @Então("a avaliação de {string} continua criada em {word} às {word} e foi atualizada em {word} às {word}")
    public void datas(String aluno, String dataCriacao, String horaCriacao, String dataAtualizacao, String horaAtualizacao) {
        var avaliacao = avaliacaoDe(aluno);
        assertEquals(RelogioMemoria.instante(dataCriacao, horaCriacao), avaliacao.criacao());
        assertEquals(RelogioMemoria.instante(dataAtualizacao, horaAtualizacao), avaliacao.atualizacao());
    }

    @Então("o professor {string} fica sem avaliações")
    public void semAvaliacoes(String professor) {
        assertTrue(avaliacoes.todos().stream().noneMatch(a -> a.professor().equals(professores.get(professor))));
    }

    @Então("a avaliação é recusada com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A avaliação deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
    }

    private void registrarTreino(String aluno, String treino, String professor, String data, String inicio, String termino,
            boolean concluido) {
        var professorId = professores.computeIfAbsent(professor, nome -> new ProfessorIdentificador(String.valueOf(professores.size() + 1)));
        var registrado = treinos.incluir(new Treino(Optional.empty(), alunos.buscarPorUsuario(aluno).getIdentificador().orElseThrow(),
                professorId, treino, RelogioMemoria.instante(data, inicio), RelogioMemoria.instante(data, termino), concluido, false));
        treinosPorNome.put(treino, registrado.identificador().orElseThrow());
    }

    private AvaliacaoProfessor avaliacaoDe(String usuario) {
        var aluno = alunos.buscarPorUsuario(usuario).getIdentificador().orElseThrow();
        return avaliacoes.todos().stream().filter(a -> a.aluno().equals(aluno)).findFirst()
                .orElseThrow(() -> new AssertionError(usuario + " não tem avaliação"));
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }
}
