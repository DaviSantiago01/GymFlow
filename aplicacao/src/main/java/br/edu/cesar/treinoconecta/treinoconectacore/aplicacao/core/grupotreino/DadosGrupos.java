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
    /** Aula da grade que o organizador pode escolher no horário, com o professor e as vagas livres. */
    public record AulaOpcao(String aula,String titulo,String professor,int vagas,int limite){}
    /** Horário oferecido para treino de grupo: vagas (uma por professor livre), se ainda aceita proposta e os professores livres nele. */
    public record HorarioOpcao(Instant inicio,Instant fim,int vagas,boolean aberto,List<AulaOpcao> aulas){public HorarioOpcao{aulas=List.copyOf(aulas);}}
    public record TreinoDetalhe(TreinoResumo treino,List<Presenca> presencas){}
}
