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
     * Agenda do dia na modalidade: os horários são os das aulas abertas da grade, e as vagas são as livres nessas aulas.
     * O organizador escolhe a aula (e com ela o professor); aulas lotadas ou em que ele já está inscrito não aparecem.
     */
    public List<HorarioOpcao> horarios(GrupoTreinoIdentificador id,LocalDate data,String modalidade){
        var usuario=servico.organizado(id).getOrganizador();var agora=servico.agora(); // confere que o aluno organiza o grupo
        var porInicio=new TreeMap<LocalTime,List<AulaLinha>>();
        aulas.aulas(Optional.of(data),Optional.of(modalidade),Optional.empty(),servico.autenticado().getUsuario()).stream().filter(a->a.status().equals(ABERTA))
                .forEach(a->porInicio.computeIfAbsent(a.inicio(),k->new ArrayList<>()).add(a));
        return porInicio.entrySet().stream().map(e->{
            var inicio=data.atTime(e.getKey()).atZone(FUSO).toInstant();
            var fim=e.getValue().stream().map(AulaLinha::fim).max(Comparator.naturalOrder()).map(f->data.atTime(f).atZone(FUSO).toInstant()).orElseThrow();
            boolean aberto=inicio.isAfter(agora.plusSeconds(ANTECEDENCIA_CONFIRMACAO_SEGUNDOS));
            int vagas=e.getValue().stream().mapToInt(GrupoTreinoAplicacaoServico::vagas).sum();
            var opcoes=aberto?e.getValue().stream().filter(a->vagas(a)>0 && !a.inscrito()).map(a->new AulaOpcao(String.valueOf(a.identificador()),a.titulo(),a.professorNome(),vagas(a),a.limite())).toList():List.<AulaOpcao>of();
            return new HorarioOpcao(inicio,fim,vagas,aberto,opcoes);}).toList();
    }
    private static int vagas(AulaLinha a){return Math.max(0,a.limite()-a.ocupacao());}
}
