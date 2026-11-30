package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.*;
import java.util.*;
import java.util.function.BiConsumer;
import org.apache.commons.lang3.Validate;
import static br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ParametrosAcademia.FUSO;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.spi.IAulaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.spi.IGrupoTreinoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.spi.IEventoDominioPublicador;
import dev.sauloaraujo.d5.framework.dominio.impl.*;
import dev.sauloaraujo.d5.framework.dominio.spi.*;
public final class GrupoTreinoServico extends AgregadoServicoAbstrato<GrupoTreinoIdentificador,GrupoTreino,AgregadoAutorizacoes<GrupoTreino>> {
    public static final String AULA_INVALIDA="Escolha uma aula aberta da grade.";
    public static final String AULA_ESGOTADA="A aula está esgotada.";
    public static final String JA_INSCRITO="Você já está inscrito nesta aula.";
    private final IGrupoTreinoRepositorio grupos;private final IAlunoRepositorio alunos;private final IAulaRepositorio aulas;private final Clock relogio;private final IEventoDominioPublicador eventos;
    public GrupoTreinoServico(ISegurancaServico seguranca,IGrupoTreinoRepositorio grupos,IAlunoRepositorio alunos,IAulaRepositorio aulas,Clock relogio,IEventoDominioPublicador eventos){super(seguranca,grupos,"Grupo %s existente","Grupo %s inexistente");this.grupos=Objects.requireNonNull(grupos);this.alunos=Objects.requireNonNull(alunos);this.aulas=Objects.requireNonNull(aulas);this.relogio=Objects.requireNonNull(relogio);this.eventos=Objects.requireNonNull(eventos);}
    public Aluno autenticado(){if(!getSegurancaServico().possuiAutorizacao("USUARIO"))throw new NaoAutorizadoExcecao("Acesso reservado ao aluno");return alunos.buscarPorUsuario(getSegurancaServico().getUsuario());}
    public AgregadoAutorizacoes<GrupoTreino> criarAutorizacoes(Optional<GrupoTreinoIdentificador> id){boolean pode=getSegurancaServico().possuiAutorizacao("USUARIO");if(pode && id.isPresent())pode=grupos.buscarPorIdentificador(id.get()).podeConsultar(autenticado().getIdentificador().orElseThrow());return new AgregadoAutorizacoes<>(false,pode,false,false);}
    public GrupoTreino criar(NomeGrupo nome,List<AlunoIdentificador> convidados){var autor=autenticado();var agora=relogio.instant();var g=GrupoTreino.criar(nome,autor,agora);for(var id:List.copyOf(convidados))g.convidar(autor.getIdentificador().orElseThrow(),alunos.buscarPorIdentificador(id),agora);return grupos.incluir(g);}
    /**
     * Executa a ação no grupo e acerta as vagas das aulas: quem deixou de ter presença confirmada em um treino libera a
     * vaga, e quem passou a ter ocupa uma, se a aula ainda estiver aberta e tiver vaga.
     */
    private GrupoTreino executar(GrupoTreinoIdentificador id,BiConsumer<GrupoTreino,Instant> acao){
        var g=grupos.bloquear(id);var antes=vagas(g);var agora=relogio.instant();
        acao.accept(g,agora);
        var depois=vagas(g);var instante=agora.atZone(FUSO).toOffsetDateTime();
        antes.stream().filter(v->!depois.contains(v)).forEach(v->aulas.cancelarInscricaoDoAluno(v.aula(),v.aluno(),instante));
        depois.stream().filter(v->!antes.contains(v)).forEach(v->ocupar(v,instante));
        grupos.alterar(g);return g;
    }
    private record Vaga(AulaIdentificador aula,AlunoIdentificador aluno){}
    private static Set<Vaga> vagas(GrupoTreino g){var r=new LinkedHashSet<Vaga>();for(var t:g.getTreinos())if(!t.cancelado())t.aula().ifPresent(a->t.confirmados().forEach(c->r.add(new Vaga(a,c))));return r;}
    private void ocupar(Vaga v,OffsetDateTime instante){
        var aula=aulas.bloquear(v.aula());
        Validate.validState(aula.situacao()==SituacaoAula.ABERTA,AULA_INVALIDA);
        Validate.validState(!aulas.existeInscricaoAtiva(v.aula(),v.aluno()),JA_INSCRITO);
        Validate.validState(aulas.contarInscritos(v.aula())<aula.limite(),AULA_ESGOTADA);
        aulas.inscrever(v.aula(),v.aluno(),instante);
    }
    public void renomear(GrupoTreinoIdentificador id,NomeGrupo nome){var a=autenticado().getIdentificador().orElseThrow();executar(id,(g,t)->g.renomear(a,nome));}
    public void convidar(GrupoTreinoIdentificador id,AlunoIdentificador destinatario){var a=autenticado().getIdentificador().orElseThrow();executar(id,(g,t)->{g.exigirOrganizador(a);g.convidar(a,alunos.buscarPorIdentificador(destinatario),t);});}
    public void responderGrupo(GrupoTreinoIdentificador id,long convite,boolean aceitar){var a=autenticado();executar(id,(g,t)->g.responderConvite(convite,a,aceitar,t));}

    /**
     * Propõe um treino em uma aula da grade: o treino assume o início, a modalidade e o professor da aula, e o
     * organizador, que já fica confirmado, ocupa uma vaga dela.
     */
    public void propor(GrupoTreinoIdentificador id,AulaIdentificador aula){
        var a=autenticado().getIdentificador().orElseThrow();
        Objects.requireNonNull(aula,"Escolha a aula do treino");
        Validate.validState(aulas.existePorIdentificador(aula),AULA_INVALIDA);
        var escolhida=aulas.buscarPorIdentificador(aula);
        var inicio=escolhida.data().atTime(escolhida.periodo().inicio()).atZone(FUSO).toInstant();
        var modalidade=new Especialidade(escolhida.modalidade());
        var grupo=executar(id,(g,t)->{
            g.exigirOrganizador(a);
            Validate.validState(escolhida.situacao()==SituacaoAula.ABERTA,AULA_INVALIDA);
            g.propor(a,aula,inicio,modalidade,escolhida.professor(),t);
        });
        var proposto=grupo.getTreinos().getLast();
        eventos.publicar(new TreinoGrupoProposto(id,aula,inicio,modalidade,escolhida.professor(),proposto.prazo(),proposto.convites().stream().map(ConviteTreino::aluno).toList(),proposto.criacao()));
    }

    /** Grupo que o aluno autenticado organiza e que ainda está ativo, para montar a agenda de propostas. */
    public GrupoTreino organizado(GrupoTreinoIdentificador id){var a=autenticado().getIdentificador().orElseThrow();var g=grupos.buscarPorIdentificador(id);g.exigirOrganizador(a);return g;}

    public Instant agora(){return relogio.instant();}

    public void responderTreino(GrupoTreinoIdentificador id,long treino,long convite,boolean confirmar){var a=autenticado().getIdentificador().orElseThrow();executar(id,(g,t)->g.responderTreino(treino,convite,a,confirmar,t));}
    public void cancelarPresenca(GrupoTreinoIdentificador id,long treino,long convite){var a=autenticado().getIdentificador().orElseThrow();executar(id,(g,t)->g.cancelarPresenca(treino,convite,a,t));}
    public void cancelarTreino(GrupoTreinoIdentificador id,long treino){var a=autenticado().getIdentificador().orElseThrow();executar(id,(g,t)->g.cancelarTreino(treino,a,t));}
    public void sair(GrupoTreinoIdentificador id){var a=autenticado().getIdentificador().orElseThrow();executar(id,(g,t)->g.sair(a,t));}
    public void encerrar(GrupoTreinoIdentificador id){var a=autenticado().getIdentificador().orElseThrow();var grupo=executar(id,(g,t)->g.encerrar(a,t));eventos.publicar(new GrupoTreinoEncerrado(id,a,grupo.getEncerramento().orElseThrow()));}
}
