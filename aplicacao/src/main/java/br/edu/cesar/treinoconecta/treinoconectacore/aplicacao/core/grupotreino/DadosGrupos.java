package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.grupotreino;

import java.time.Instant;
import java.util.*;
public final class DadosGrupos {
    private DadosGrupos(){}
    public record Pagina<T>(List<T> itens,long total,int pagina,int tamanho){public Pagina{itens=List.copyOf(itens);}}
    public record AlunoOpcao(String identificador,String nome,String usuario){}
    public record Contexto(String aluno,String nome,String academia,Instant agora){}
    public record Membro(String identificador,String aluno,String nome,Instant entrada,Optional<Instant> saida,boolean organizador){}
    public record ConviteEntrada(String identificador,String grupo,String grupoNome,String organizadorNome,String aluno,String alunoNome,String situacao,Instant envio,Optional<Instant> resposta){}
    public record Presenca(String identificador,String aluno,String nome,String situacao,Instant criacao,Optional<Instant> resposta,Optional<Instant> cancelamento,Optional<String> motivo){}
    public record TreinoResumo(String identificador,String grupo,String grupoNome,Instant inicio,Instant prazo,Optional<Instant> cancelamento,int convidados,int confirmados,int pendentes,Optional<Presenca> meuConvite,boolean souOrganizador,boolean membro,Instant agora,Optional<String> professor){}
    public record GrupoDetalhe(GrupoTreinoProjecao grupo,List<Membro> membros,List<ConviteEntrada> pendentes,Pagina<TreinoResumo> treinos,Instant agora){}
    /** Por que uma aula do horário pode ou não receber o treino do grupo. */
    public enum SituacaoAulaOpcao { DISPONIVEL, LOTADA, INSCRITO, ENCERRADA }
    /** Aula aberta da grade no horário, com modalidade, professor e vagas livres; só as disponíveis podem ser escolhidas. */
    public record AulaOpcao(String aula,String titulo,String modalidade,String professor,Instant inicio,Instant fim,int vagas,int limite,SituacaoAulaOpcao situacao){}
    /**
     * Faixa de uma hora da grade do dia para o treino de grupo: aberta enquanto ainda puder ter aula começando daqui a
     * mais de uma hora; vagas somam as livres das aulas disponíveis.
     */
    public record HorarioOpcao(Instant inicio,Instant fim,boolean aberto,int vagas,List<AulaOpcao> aulas){public HorarioOpcao{aulas=List.copyOf(aulas);}}
    public record TreinoDetalhe(TreinoResumo treino,List<Presenca> presencas){}
}
