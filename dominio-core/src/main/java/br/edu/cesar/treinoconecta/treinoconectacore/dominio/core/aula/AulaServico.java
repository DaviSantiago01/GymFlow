package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.commons.lang3.Validate;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Autorizacao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.spi.IAulaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.SituacaoProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.spi.IProfissionalRepositorio;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class AulaServico extends AgregadoServicoAbstrato<AulaIdentificador,Aula,AulaAutorizacoes> {
    public static final String INEXISTENTE = "Aula %s não encontrada";
    public static final String MODALIDADE_NAO_ATENDIDA = "O professor não atende a modalidade %s.";
    public static final String FORA_DA_DISPONIBILIDADE = "A aula precisa estar dentro da disponibilidade do professor nesse dia.";
    public static final String PROFESSOR_INATIVO = "O professor desta aula está inativo; as inscrições estão encerradas.";
    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private final IAulaRepositorio aulas;
    private final IAlunoRepositorio alunos;
    private final IProfissionalRepositorio profissionais;
    private final Clock relogio;
    /** Sujeito do padrão Observer: quem quiser saber dos cancelamentos se inscreve aqui. */
    private final List<OuvinteAula> ouvintes = new CopyOnWriteArrayList<>();

    public AulaServico(ISegurancaServico seguranca, IAulaRepositorio aulas, IAlunoRepositorio alunos,
            IProfissionalRepositorio profissionais, Clock relogio) {
        super(seguranca,aulas,"Aula %s já existe",INEXISTENTE);
        this.aulas=Objects.requireNonNull(aulas); this.alunos=Objects.requireNonNull(alunos);
        this.profissionais=Objects.requireNonNull(profissionais); this.relogio=Objects.requireNonNull(relogio);
        adicionarOuvinte(new CancelamentoDasInscricoes(aulas));
    }

    public void adicionarOuvinte(OuvinteAula ouvinte) {
        ouvintes.add(Objects.requireNonNull(ouvinte));
    }

    public void removerOuvinte(OuvinteAula ouvinte) {
        ouvintes.remove(ouvinte);
    }

    @Override public AulaAutorizacoes criarAutorizacoes(Optional<AulaIdentificador> identificador) {
        Objects.requireNonNull(identificador);
        boolean gestor=gestor();
        return new AulaAutorizacoes(gestor||getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name()),
                gestor,gestor,gestor);
    }

    public Aula cadastrar(DadosAula dados) {
        validarAutorizacao(Optional.empty(),AulaAutorizacoes::getCriar);
        validarProfessor(dados);
        Validate.validState(!aulas.existeChoque(dados.professor(),dados.data(),dados.periodo().inicio(),dados.periodo().fim(),Optional.empty()),
                "O professor já possui aula sobreposta nesse dia.");
        return aulas.incluir(Aula.cadastrar(dados));
    }

    public Aula editar(AulaIdentificador identificador,DadosAula dados) {
        validarAutorizacao(Optional.of(identificador),AulaAutorizacoes::getAlterar);
        var atual=aulas.bloquear(identificador);
        validarProfessor(dados);
        Validate.validState(!aulas.existeChoque(dados.professor(),dados.data(),dados.periodo().inicio(),dados.periodo().fim(),Optional.of(identificador)),
                "O professor já possui aula sobreposta nesse dia.");
        var editada=atual.editar(dados,aulas.contarInscritos(identificador)); aulas.alterar(editada); return editada;
    }

    public Aula cancelar(AulaIdentificador identificador) {
        validarAutorizacao(Optional.of(identificador),AulaAutorizacoes::getExcluir);
        var atual=aulas.bloquear(identificador); var cancelada=atual.cancelar();
        aulas.alterar(cancelada);
        var instante=OffsetDateTime.now(relogio);
        for (var ouvinte : ouvintes) {
            ouvinte.aulaCancelada(identificador, atual, instante);
        }
        return cancelada;
    }

    public void inscrever(AulaIdentificador identificador) {
        validarAlunoAutenticado();
        var aluno=alunos.buscarPorUsuario(getSegurancaServico().getUsuario());
        Validate.validState(aluno.isAtivo(),"Aluno inativo não pode se inscrever.");
        var alunoId=aluno.getIdentificador().orElseThrow();
        var aula=aulas.bloquear(identificador);
        var agora=LocalDateTime.now(relogio.withZone(FUSO));
        Validate.validState(aula.situacao()==SituacaoAula.ABERTA && LocalDateTime.of(aula.data(),aula.periodo().inicio()).isAfter(agora),
                "As inscrições desta aula estão encerradas.");
        Validate.validState(profissionais.existePorIdentificador(aula.professor())
                && profissionais.buscarPorIdentificador(aula.professor()).ativo(),PROFESSOR_INATIVO);
        Validate.validState(!aulas.existeInscricaoAtiva(identificador,alunoId),"Você já está inscrito nesta aula.");
        Validate.validState(aulas.contarInscritos(identificador)<aula.limite(),"A aula está esgotada.");
        aulas.inscrever(identificador,alunoId,OffsetDateTime.now(relogio));
    }

    public void cancelarInscricao(Long inscricao) {
        var aluno=alunoAutenticado();
        var cancelada=aulas.inscricaoAtiva(inscricao);var instante=OffsetDateTime.now(relogio);
        Validate.validState(aulas.cancelarInscricao(inscricao,aluno,instante),
                "O cancelamento só pode ocorrer até 30 minutos antes do início.");
        cancelada.ifPresent(i->avisarInscricaoCancelada(i,instante));
    }

    public void cancelarInscricaoGestao(Long inscricao) {
        validarAutorizacao(Optional.empty(),AulaAutorizacoes::getCriar);
        var cancelada=aulas.inscricaoAtiva(inscricao);var instante=OffsetDateTime.now(relogio);
        Validate.validState(aulas.cancelarInscricaoGestao(inscricao,instante),"A inscrição não está ativa.");
        cancelada.ifPresent(i->avisarInscricaoCancelada(i,instante));
    }

    private void avisarInscricaoCancelada(InscricaoAula inscricao,OffsetDateTime instante) {
        for (var ouvinte : ouvintes) {
            ouvinte.inscricaoCancelada(inscricao.aula(), inscricao.aluno(), instante);
        }
    }

    /** F013: a aula é dada por um professor ativo, numa modalidade que ele atende e dentro da disponibilidade dele. */
    private void validarProfessor(DadosAula dados) {
        Validate.validState(profissionais.existePorIdentificador(dados.professor()),"Professor não encontrado.");
        var professor=profissionais.buscarPorIdentificador(dados.professor());
        Validate.validState(professor.getSituacao()==SituacaoProfissional.ATIVO && professor.professor(),"Selecione um professor ativo cadastrado.");
        Validate.validState(atende(professor,dados.modalidade()),MODALIDADE_NAO_ATENDIDA.formatted(dados.modalidade()));
        Validate.validState(professor.disponivelEm(dados.data().getDayOfWeek(),dados.periodo().inicio(),dados.periodo().fim()),
                FORA_DA_DISPONIBILIDADE);
    }
    private static boolean atende(Profissional professor,String modalidade) {
        var nome=modalidade.strip();
        return nome.length()>=2 && nome.length()<=Especialidade.TAMANHO_NOME && professor.atende(new Especialidade(nome));
    }
    private boolean gestor() { return getSegurancaServico().possuiAutorizacao(Autorizacao.ADMINISTRADOR.name()) || getSegurancaServico().possuiAutorizacao(Autorizacao.PERSONAL.name()); }
    private void validarAlunoAutenticado() { if (!getSegurancaServico().possuiAutorizacao(Autorizacao.USUARIO.name())) throw new NaoAutorizadoExcecao("Ação disponível para aluno autenticado"); }
    private AlunoIdentificador alunoAutenticado() { validarAlunoAutenticado(); return alunos.buscarPorUsuario(getSegurancaServico().getUsuario()).getIdentificador().orElseThrow(); }
}
