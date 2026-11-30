package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ParametrosAcademia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.AcademiaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.Aula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.PeriodoAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.SituacaoAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AlunoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.AulaRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.EventosMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.GrupoTreinoRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.ProfissionalRepositorioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.RelogioMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria.SegurancaMemoria;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

public class GrupoTreinoStepDefinitions {
    private static final AcademiaIdentificador UNIDADE_PAULISTA = new AcademiaIdentificador("1");
    private static final AcademiaIdentificador OUTRA_UNIDADE = new AcademiaIdentificador("2");
    /** Modalidade e professor das aulas dos cenários que não tratam deles. */
    private static final String MODALIDADE_PADRAO = "Musculação";
    private static final String PROFESSOR_PADRAO = "Carlos Lima";
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Map<String, SituacaoConviteTreino> PRESENCAS = Map.of("pendente", SituacaoConviteTreino.PENDENTE,
            "confirmada", SituacaoConviteTreino.CONFIRMADO, "expirada", SituacaoConviteTreino.EXPIRADO,
            "cancelada", SituacaoConviteTreino.CANCELADO, "recusada", SituacaoConviteTreino.RECUSADO);

    private final SegurancaMemoria seguranca = new SegurancaMemoria();
    private final AlunoRepositorioMemoria alunos = new AlunoRepositorioMemoria();
    private final GrupoTreinoRepositorioMemoria grupos = new GrupoTreinoRepositorioMemoria();
    private final AulaRepositorioMemoria aulas = new AulaRepositorioMemoria();
    private final EventosMemoria eventos = new EventosMemoria();
    private final GrupoTreinoServico servico = new GrupoTreinoServico(seguranca, grupos, alunos, aulas,
            RelogioMemoria.ACADEMIA, eventos);
    private final Map<String, ProfissionalIdentificador> professores = new HashMap<>();
    private final Map<String, AulaIdentificador> grade = new HashMap<>();
    /** Serviço da grade com os treinos de grupo registrados como ouvintes, como na configuração da infraestrutura. */
    private final AulaServico aulaServico = new AulaServico(seguranca, aulas, alunos, new ProfissionalRepositorioMemoria(),
            RelogioMemoria.ACADEMIA);
    {
        aulaServico.adicionarOuvinte(new SincronizacaoTreinosGrupo(grupos));
    }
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

    @Dado("que a grade tem a aula {string} em {word} às {word} com {int} vaga(s)")
    public void aula(String titulo, String data, String hora, int vagas) {
        aulaDe(titulo, MODALIDADE_PADRAO, PROFESSOR_PADRAO, data, hora, vagas);
    }

    /** As aulas da grade duram 50 minutos, como as cadastradas pelo gestor. */
    @Dado("que a grade tem a aula {string} de {string} com {string} em {word} às {word} com {int} vaga(s)")
    public void aulaDe(String titulo, String modalidade, String professor, String data, String hora, int vagas) {
        var inicio = LocalTime.parse(hora);
        var id = professores.computeIfAbsent(professor, n -> new ProfissionalIdentificador(String.valueOf(professores.size() + 1)));
        var aula = aulas.incluir(new Aula(Optional.empty(), titulo, modalidade, Optional.empty(), LocalDate.parse(data, DATA),
                new PeriodoAula(inicio, inicio.plusMinutes(50)), vagas, id, SituacaoAula.ABERTA));
        grade.put(titulo, aula.getIdentificador().orElseThrow());
    }

    @Dado("que {string} já se inscreveu pela grade na aula {string}")
    public void inscreveu(String aluno, String titulo) {
        aulas.inscrever(grade.get(titulo), aluno(aluno), OffsetDateTime.now(RelogioMemoria.ACADEMIA.withZone(ParametrosAcademia.FUSO)));
    }

    @Quando("a academia cancela a aula {string}")
    public void academiaCancela(String titulo) {
        seguranca.autenticar("gestor", "ADMINISTRADOR");
        tentar(() -> aulaServico.cancelar(grade.get(titulo)));
    }

    @Quando("{string} cancela a inscrição na aula {string} pela grade")
    public void cancelaPelaGrade(String aluno, String titulo) {
        var inscricao = aulas.inscricoes(grade.get(titulo)).stream().filter(i -> i.ativa() && i.aluno().equals(aluno(aluno)))
                .findFirst().orElseThrow();
        seguranca.autenticarAluno(aluno);
        tentar(() -> aulaServico.cancelarInscricao(inscricao.id()));
    }

    @Dado("que a aula {string} foi cancelada")
    public void aulaCancelada(String titulo) {
        aulas.alterar(aulas.buscarPorIdentificador(grade.get(titulo)).cancelar());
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

    @Dado("que {string} organiza o grupo {string} com treino na aula {string}")
    public void organizaComTreino(String organizador, String nome, String aula) {
        seguranca.autenticarAluno(organizador);
        servico.criar(new NomeGrupo(nome), List.of());
        servico.propor(grupo(nome).getIdentificador().orElseThrow(), grade.get(aula));
    }

    @Dado("que o grupo {string} de {string} com {string} tem treino na aula {string}")
    public void grupoComTreino(String nome, String organizador, String membro, String aula) {
        organiza(organizador, nome, membro);
        servico.propor(grupo(nome).getIdentificador().orElseThrow(), grade.get(aula));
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

    @Quando("{string} propõe um treino do grupo {string} na aula {string}")
    public void propor(String organizador, String nome, String aula) {
        seguranca.autenticarAluno(organizador);
        tentar(() -> servico.propor(grupo(nome).getIdentificador().orElseThrow(), grade.get(aula)));
    }

    @Então("o treino das {word} é de {string} com {string}")
    public void modalidadeEProfessor(String hora, String modalidade, String professor) {
        var treino = treino(hora);
        assertEquals(Optional.of(new Especialidade(modalidade)), treino.modalidade());
        assertEquals(Optional.of(professores.get(professor)), treino.professor());
    }

    /** Vagas livres = limite da aula menos as inscrições ativas, sejam de treinos de grupo ou feitas na grade. */
    @Então("a aula {string} tem {int} vaga(s) livre(s)")
    public void vagasLivres(String titulo, int vagas) {
        var id = grade.get(titulo);
        assertEquals(vagas, aulas.buscarPorIdentificador(id).limite() - aulas.contarInscritos(id));
    }

    @Então("{string} está inscrito na aula {string}")
    public void inscrito(String aluno, String titulo) {
        assertTrue(aulas.existeInscricaoAtiva(grade.get(titulo), aluno(aluno)));
    }

    @Então("{string} não está inscrito na aula {string}")
    public void naoInscrito(String aluno, String titulo) {
        assertFalse(aulas.existeInscricaoAtiva(grade.get(titulo), aluno(aluno)));
    }

    @Quando("{string} cancela o treino das {word}")
    public void cancelarTreino(String organizador, String hora) {
        var treino = treino(hora);
        seguranca.autenticarAluno(organizador);
        tentar(() -> servico.cancelarTreino(grupo(grupoAtual).getIdentificador().orElseThrow(), treino.identificador().orElseThrow()));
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
