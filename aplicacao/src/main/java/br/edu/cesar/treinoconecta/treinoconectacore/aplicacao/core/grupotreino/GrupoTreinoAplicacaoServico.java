package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.grupotreino;

import java.time.LocalDate;
import java.time.LocalTime;
import static br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ParametrosAcademia.*;
import java.util.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.grupotreino.spi.IGrupoTreinoAplicacaoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.aula.spi.IAulaAplicacaoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.aulasdesafios.AulasDesafiosDados.AulaLinha;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.grupotreino.DadosGrupos.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.GradeHorarios;
import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
public final class GrupoTreinoAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<GrupoTreinoIdentificador,GrupoTreino,AgregadoAutorizacoes<GrupoTreino>,GrupoTreinoProjecao,GrupoTreinoConsulta> {
    private static final String ABERTA="ABERTA";
    private final IGrupoTreinoAplicacaoRepositorio consultas;private final IAulaAplicacaoRepositorio aulas;private final GrupoTreinoServico servico;
    public GrupoTreinoAplicacaoServico(IGrupoTreinoAplicacaoRepositorio consultas,IAulaAplicacaoRepositorio aulas,GrupoTreinoServico servico){super(consultas,servico);this.consultas=Objects.requireNonNull(consultas);this.aulas=Objects.requireNonNull(aulas);this.servico=Objects.requireNonNull(servico);}
    private AlunoIdentificador aluno(){return servico.autenticado().getIdentificador().orElseThrow();}
    public Contexto contexto(){return consultas.contexto(aluno());}
    public Pagina<AlunoOpcao> alunos(String busca,int pagina,Optional<GrupoTreinoIdentificador> grupo){return consultas.alunos(aluno(),busca,pagina,grupo);}
    public GrupoDetalhe detalhe(GrupoTreinoIdentificador id,boolean historico,int pagina){return consultas.detalhe(id,aluno(),historico,pagina);}
    public TreinoDetalhe treino(GrupoTreinoIdentificador id,long treino){return consultas.treino(id,treino,aluno());}
    public Pagina<ConviteEntrada> convites(int pagina,boolean historico){return consultas.convites(aluno(),pagina,historico);}
    public Pagina<TreinoResumo> convitesTreino(int pagina,boolean historico){return consultas.convitesTreino(aluno(),pagina,historico);}
    public List<TreinoResumo> agendamentos(){return consultas.agendamentos(aluno());}
    /** Modalidades que o organizador pode escolher: as das aulas abertas da grade de hoje em diante, sem repetição. */
    public List<String> modalidades(){
        var usuario=servico.autenticado().getUsuario();var hoje=servico.agora().atZone(FUSO).toLocalDate();
        var porChave=new TreeMap<String,String>();
        aulas.aulas(Optional.empty(),Optional.empty(),Optional.empty(),usuario).stream().filter(a->a.status().equals(ABERTA) && !a.data().isBefore(hoje))
                .forEach(a->porChave.putIfAbsent(new Especialidade(a.modalidade()).chave(),a.modalidade().strip()));
        return List.copyOf(porChave.values());
    }
    /**
     * Agenda do dia para o treino de grupo (F013 RN007 e regras do treino de grupo): todas as faixas de uma hora do
     * funcionamento, cada uma com as aulas abertas da grade que começam nela (professor ativo, ainda não iniciadas),
     * opcionalmente de uma modalidade. Uma aula só pode receber o grupo se começar daqui a mais de uma hora — a
     * confirmação encerra uma hora antes —, tiver vaga e o organizador ainda não estiver inscrito nela.
     */
    public List<HorarioOpcao> horarios(GrupoTreinoIdentificador id,LocalDate data,Optional<String> modalidade){
        servico.organizado(id); // confere que o aluno organiza o grupo
        var agora=servico.agora();var limite=agora.plusSeconds(ANTECEDENCIA_CONFIRMACAO_SEGUNDOS);
        var chave=modalidade.filter(m->!m.isBlank()).map(m->new Especialidade(m).chave());
        var doDia=aulas.aulasDaGrade(data,java.time.LocalDateTime.ofInstant(agora,FUSO),servico.autenticado().getUsuario()).stream()
                .filter(a->chave.isEmpty() || new Especialidade(a.modalidade()).chave().equals(chave.get())).toList();
        var porFaixa=new HashMap<LocalTime,List<AulaLinha>>();
        doDia.forEach(a->porFaixa.computeIfAbsent(GradeHorarios.faixaDe(a.inicio()),f->new ArrayList<>()).add(a));
        return GradeHorarios.faixas(data,doDia.stream().map(AulaLinha::inicio).toList()).stream().map(faixa->{
            var inicio=data.atTime(faixa).atZone(FUSO).toInstant();var fim=inicio.plusSeconds(3600);
            var opcoes=porFaixa.getOrDefault(faixa,List.of()).stream().map(a->opcao(a,data,limite)).toList();
            int vagas=opcoes.stream().filter(o->o.situacao()==SituacaoAulaOpcao.DISPONIVEL).mapToInt(AulaOpcao::vagas).sum();
            return new HorarioOpcao(inicio,fim,fim.isAfter(limite),vagas,opcoes);}).toList();
    }
    private static AulaOpcao opcao(AulaLinha a,LocalDate data,java.time.Instant limite){
        var inicio=data.atTime(a.inicio()).atZone(FUSO).toInstant();var fim=data.atTime(a.fim()).atZone(FUSO).toInstant();
        var situacao=!inicio.isAfter(limite)?SituacaoAulaOpcao.ENCERRADA:a.inscrito()?SituacaoAulaOpcao.INSCRITO:vagas(a)<=0?SituacaoAulaOpcao.LOTADA:SituacaoAulaOpcao.DISPONIVEL;
        return new AulaOpcao(String.valueOf(a.identificador()),a.titulo(),a.modalidade(),a.professorNome(),inicio,fim,vagas(a),a.limite(),situacao);
    }
    private static int vagas(AulaLinha a){return Math.max(0,a.limite()-a.ocupacao());}
}
