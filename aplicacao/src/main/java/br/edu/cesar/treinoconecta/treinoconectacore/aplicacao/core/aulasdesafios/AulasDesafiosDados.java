package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.aulasdesafios;

import java.math.BigDecimal;import java.time.*;import org.jspecify.annotations.Nullable;import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.Aula;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class AulasDesafiosDados {
 private AulasDesafiosDados(){}
 public record AulaLinha(long identificador,String titulo,String modalidade,@Nullable String descricao,LocalDate data,LocalTime inicio,LocalTime fim,int limite,int ocupacao,String status,long professor,String professorNome,boolean inscrito,@Nullable Long inscricao) implements IProjecao<Aula>{}
 public record DesafioLinha(long identificador,String titulo,String indicador,LocalDate inicio,LocalDate fim,String status,int participantes) implements dev.sauloaraujo.d5.framework.aplicacao.IProjecao<br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.Desafio>{}
 public record PessoaLinha(long identificador,String nome){}
 /** Faixa de uma hora da grade do dia, com as aulas abertas que começam nela; encerrada quando já passou. */
 public record HorarioGrade(LocalTime inicio,LocalTime fim,boolean encerrado,java.util.List<AulaLinha> aulas){public HorarioGrade{aulas=java.util.List.copyOf(aulas);}}
 /** Grade completa de um dia, no horário de funcionamento da academia. */
 public record GradeDia(LocalDate data,java.util.List<HorarioGrade> horarios){public GradeDia{horarios=java.util.List.copyOf(horarios);}}
 public record InscricaoLinha(long identificador,String titulo,String modalidade,LocalDate data,LocalTime inicio,String professor,String status,OffsetDateTime registro,String nome){ }
 public record NotificacaoLinha(long identificador,String aula,String aluno,String mensagem,OffsetDateTime registro,boolean lida){}
 public record AvaliacaoLinha(long identificador,long desafio,long aluno,String alunoNome,long profissional,String profissionalNome,String tipo,BigDecimal peso,BigDecimal cintura,BigDecimal gordura,OffsetDateTime registro,boolean bloqueada){}
 public record EvolucaoLinha(long aluno,String nome,String indicador,BigDecimal meta,@Nullable BigDecimal pesoInicial,@Nullable BigDecimal pesoAtual,@Nullable BigDecimal cinturaInicial,@Nullable BigDecimal cinturaAtual,@Nullable BigDecimal gorduraInicial,@Nullable BigDecimal gorduraAtual){}
}
