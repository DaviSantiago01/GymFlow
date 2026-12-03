package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.aula.spi;

import java.time.LocalDate;import java.time.LocalDateTime;import java.util.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.aulasdesafios.*;
import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IAulaAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<AulasDesafiosDados.AulaLinha,AulasDesafiosConsulta>{
 List<AulasDesafiosDados.AulaLinha> aulas(Optional<LocalDate> data,Optional<String> modalidade,Optional<String> busca,String usuario);
 Optional<AulasDesafiosDados.AulaLinha> aula(long id,String usuario);
 List<AulasDesafiosDados.InscricaoLinha> minhasAulas(String usuario);
 List<AulasDesafiosDados.InscricaoLinha> inscritos(long aula);
 List<AulasDesafiosDados.NotificacaoLinha> notificacoes(String usuario);
 List<AulasDesafiosDados.PessoaLinha> professores();
 /** Grade do aluno: só aulas abertas que ainda não começaram (data posterior a hoje, ou hoje depois de agora). */
 List<AulasDesafiosDados.ModalidadeGrade> modalidadesDaGrade(LocalDateTime agora);
 List<AulasDesafiosDados.ProfessorGrade> professoresDaGrade(String modalidade,LocalDateTime agora);
 List<AulasDesafiosDados.AulaLinha> aulasDaGrade(String modalidade,long professor,LocalDateTime agora,String usuario);
}
