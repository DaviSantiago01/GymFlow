package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.AcademiaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AulaRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.EventosMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.GrupoTreinoRepositorioMemoria;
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

public class GrupoTreinoStepDefinitions {
    private static final AcademiaIdentificador UNIDADE_PAULISTA = new AcademiaIdentificador("1");
    private static final AcademiaIdentificador OUTRA_UNIDADE = new AcademiaIdentificador("2");
    private static final Map<String, SituacaoConviteTreino> PRESENCAS = Map.of("pendente", SituacaoConviteTreino.PENDENTE,
            "confirmada", SituacaoConviteTreino.CONFIRMADO, "expirada", SituacaoConviteTreino.EXPIRADO,
            "cancelada", SituacaoConviteTreino.CANCELADO, "recusada", SituacaoConviteTreino.RECUSADO);

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final GrupoTreinoRepositorioMemoria grupos = new GrupoTreinoRepositorioMemoria();
    private final ProfissionalRepositorioMemoria profissionais = new ProfissionalRepositorioMemoria();
    private final EventosMemoria eventos = new EventosMemoria();
    private final GrupoTreinoServico servico = new GrupoTreinoServico(seguranca, grupos, alunos, profissionais,
            new AulaRepositorioMemoria(), RelogioMemoria.ACADEMIA, eventos);
    private final Map<String, ProfissionalIdentificador> professores = new HashMap<>();
    private String grupoAtual;
    private RuntimeException recusa;

    @Dado("que a {string} tem os alunos {string}, {string} e {string}")
    public void alunosDaUnidade(String unidade, String primeiro, String segundo, String terceiro) {
        for (var usuario : List.of(primeiro, segundo, terceiro)) {
            alunos.incluir(new Aluno(Optional.empty(), usuario, usuario, UNIDADE_PAULISTA));
        }
    }

    @Dado("que {string} é aluno de outra unidade")
    public void alunoDeOutraUnidade(String usuario) {
        alunos.incluir(new Aluno(Optional.empty(), usuario, usuario, OUTRA_UNIDADE));
    }

    @Dado("que o professor {string} trabalha às sextas das {word} às {word}")
    public void professor(String nome, String inicio, String fim) {
        var id = new ProfissionalIdentificador(String.valueOf(professores.size() + 1));
        profissionais.incluir(new Profissional(Optional.of(id), nome, new Cpf("52998224725"), new Cref("012345-G/SP"),
                "carlos.lima@academia.com.br", Set.of(ClassificacaoProfissional.PROFESSOR), List.of(),
                List.of(DisponibilidadeProfissional.nova(DayOfWeek.FRIDAY, LocalTime.parse(inicio), LocalTime.parse(fim))),
                SituacaoProfissional.ATIVO));
        professores.put(nome, id);
    }

    @Dado("que {string} criou o grupo {string} convidando {string}")
    public void criou(String organizador, String nome, String convidado) {
        seguranca.autenticarAluno(organizador);
        servico.criar(new NomeGrupo(nome), List.of(aluno(convidado)));
        grupoAtual = nome.strip();
    }

    @Quando("{string} cria o grupo {string} convidando {string}")
    public void criar(String organizador, String nome, String convidado) {
        tentar(() -> criou(organizador, nome, convidado));
    }

    @Dado("que {string} organiza o grupo {string} com {string} como membro")
    public void organiza(String organizador, String nome, String membro) {
        criou(organizador, nome, membro);
        responder(membro, membro, true);
        seguranca.autenticarAluno(organizador);
    }

    @Dado("que {string} organiza o grupo {string} com treino em {word} às {word} com {string}")
    public void organizaComTreino(String organizador, String nome, String data, String hora, String professor) {
        seguranca.autenticarAluno(organizador);
        servico.criar(new NomeGrupo(nome), List.of());
        servico.propor(grupo(nome).getIdentificador().orElseThrow(), RelogioMemoria.instante(data, hora), professores.get(professor));
    }

    @Dado("que o grupo {string} de {string} com {string} tem treino em {word} às {word} com {string}")
    public void grupoComTreino(String nome, String organizador, String membro, String data, String hora, String professor) {
        organiza(organizador, nome, membro);
        servico.propor(grupo(nome).getIdentificador().orElseThrow(), RelogioMemoria.instante(data, hora), professores.get(professor));
    }

    @Quando("{string} tenta renomear o grupo {string} para {string}")
    public void renomear(String aluno, String nome, String novoNome) {
        seguranca.autenticarAluno(aluno);
        tentar(() -> servico.renomear(grupo(nome).getIdentificador().orElseThrow(), new NomeGrupo(novoNome)));
    }

    @Quando("{string} convida {string} para o grupo {string}")
    public void convidar(String organizador, String convidado, String nome) {
        seguranca.autenticarAluno(organizador);
        tentar(() -> servico.convidar(grupo(nome).getIdentificador().orElseThrow(), aluno(convidado)));
    }

    @Quando("{string} aceita o convite para o grupo {string}")
    public void aceitar(String convidado, String nome) {
        tentar(() -> responder(convidado, convidado, true));
    }

    @Quando("{string} recusa o convite para o grupo {string}")
    public void recusar(String convidado, String nome) {
        tentar(() -> responder(convidado, convidado, false));
    }

    @Quando("{string} tenta aceitar o convite de {string} para o grupo {string}")
    public void aceitarDeOutro(String aluno, String convidado, String nome) {
        tentar(() -> responder(convidado, aluno, true));
    }

    @Quando("{string} propõe um treino do grupo {string} em {word} às {word} com {string}")
    public void propor(String organizador, String nome, String data, String hora, String professor) {
        seguranca.autenticarAluno(organizador);
        tentar(() -> servico.propor(grupo(nome).getIdentificador().orElseThrow(), RelogioMemoria.instante(data, hora),
                professores.get(professor)));
    }

    @Dado("que {string} confirmou a presença no treino das {word}")
    public void confirmou(String aluno, String hora) {
        responderPresenca(aluno, aluno, hora);
    }

    @Quando("{string} confirma a presença no treino das {word}")
    public void confirmar(String aluno, String hora) {
        tentar(() -> responderPresenca(aluno, aluno, hora));
    }

    @Quando("{string} tenta confirmar a presença de {string} no treino das {word}")
    public void confirmarDeOutro(String aluno, String convidado, String hora) {
        tentar(() -> responderPresenca(convidado, aluno, hora));
    }

    @Quando("{string} cancela a presença no treino das {word}")
    public void cancelarPresenca(String aluno, String hora) {
        var treino = treino(hora);
        seguranca.autenticarAluno(aluno);
        tentar(() -> servico.cancelarPresenca(grupo(grupoAtual).getIdentificador().orElseThrow(), treino.identificador().orElseThrow(),
                convite(treino, aluno).identificador().orElseThrow()));
    }

    /** Mesmo procedimento da rotina agendada da infraestrutura, que roda a cada minuto. */
    @Quando("as confirmações vencidas são encerradas")
    public void encerrarConfirmacoes() {
        var agora = RelogioMemoria.ACADEMIA.instant();
        for (var id : grupos.vencidos(agora, 100)) {
            var grupo = grupos.bloquear(id);
            grupo.expirar(agora);
            grupos.alterar(grupo);
        }
    }

    @Quando("{string} sai do grupo {string}")
    public void sair(String aluno, String nome) {
        seguranca.autenticarAluno(aluno);
        tentar(() -> servico.sair(grupo(nome).getIdentificador().orElseThrow()));
    }

    @Quando("{string} encerra o grupo {string}")
    public void encerrar(String organizador, String nome) {
        seguranca.autenticarAluno(organizador);
        tentar(() -> servico.encerrar(grupo(nome).getIdentificador().orElseThrow()));
    }

    @Então("o grupo {string} é organizado por {string}")
    public void organizador(String nome, String aluno) {
        assertEquals(aluno(aluno), grupo(nome).getOrganizador());
    }

    @Então("{string} participa do grupo {string}")
    public void participa(String aluno, String nome) {
        assertTrue(grupo(nome).membro(aluno(aluno)));
    }

    @Então("{string} não participa do grupo {string}")
    public void naoParticipa(String aluno, String nome) {
        assertFalse(grupo(nome).membro(aluno(aluno)));
    }

    @Então("{string} tem um convite pendente para o grupo {string}")
    public void convitePendente(String aluno, String nome) {
        assertTrue(grupo(nome).getConvites().stream()
                .anyMatch(c -> c.aluno().equals(aluno(aluno)) && c.situacao() == SituacaoConviteGrupo.PENDENTE));
    }

    @Então("o treino das {word} tem prazo de confirmação até as {word}")
    public void prazo(String hora, String prazo) {
        assertEquals(prazo, RelogioMemoria.hora(treino(hora).prazo()));
        assertEquals(1, eventos.doTipo(TreinoGrupoProposto.class).size());
    }

    @Então("a presença de {string} no treino das {word} está {string}")
    public void presenca(String aluno, String hora, String situacao) {
        assertEquals(PRESENCAS.get(situacao), convite(treino(hora), aluno).situacao());
    }

    @Então("o grupo {string} fica encerrado")
    public void encerrado(String nome) {
        assertTrue(grupo(nome).getEncerramento().isPresent());
        assertEquals(1, eventos.doTipo(GrupoTreinoEncerrado.class).size());
    }

    @Então("o treino das {word} fica cancelado")
    public void treinoCancelado(String hora) {
        assertTrue(treino(hora).cancelado());
    }

    @Então("o histórico do grupo {string} mantém {int} participações")
    public void historico(String nome, int quantidade) {
        assertEquals(quantidade, grupo(nome).getParticipacoes().size());
    }

    @Então("o grupo recusa a operação com a mensagem {string}")
    public void recusada(String mensagem) {
        assertNotNull(recusa, "A operação deveria ter sido recusada");
        assertEquals(mensagem, recusa.getMessage());
    }

    private void responder(String convidado, String quemResponde, boolean aceitar) {
        var grupo = grupo(grupoAtual);
        var convite = grupo.getConvites().stream().filter(c -> c.aluno().equals(aluno(convidado))).findFirst().orElseThrow();
        seguranca.autenticarAluno(quemResponde);
        servico.responderGrupo(grupo.getIdentificador().orElseThrow(), convite.identificador().orElseThrow(), aceitar);
    }

    private void responderPresenca(String convidado, String quemResponde, String hora) {
        var treino = treino(hora);
        seguranca.autenticarAluno(quemResponde);
        servico.responderTreino(grupo(grupoAtual).getIdentificador().orElseThrow(), treino.identificador().orElseThrow(),
                convite(treino, convidado).identificador().orElseThrow(), true);
    }

    private AlunoIdentificador aluno(String usuario) {
        return alunos.buscarPorUsuario(usuario).getIdentificador().orElseThrow();
    }

    private GrupoTreino grupo(String nome) {
        return grupos.todos().stream().filter(g -> g.getNome().toString().equals(nome)).findFirst()
                .orElseThrow(() -> new AssertionError("Grupo " + nome + " não encontrado"));
    }

    private TreinoGrupo treino(String hora) {
        return grupo(grupoAtual).getTreinos().stream().filter(t -> RelogioMemoria.hora(t.inicio()).equals(hora)).findFirst()
                .orElseThrow(() -> new AssertionError("Treino das " + hora + " não encontrado"));
    }

    private ConviteTreino convite(TreinoGrupo treino, String usuario) {
        return treino.convites().stream().filter(c -> c.aluno().equals(aluno(usuario))).findFirst().orElseThrow();
    }

    private void tentar(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException e) {
            recusa = e;
        }
    }
}
