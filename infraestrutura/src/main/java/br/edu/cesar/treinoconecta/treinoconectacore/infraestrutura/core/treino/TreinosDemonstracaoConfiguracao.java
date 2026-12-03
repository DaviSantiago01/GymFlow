package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.treino;

import java.time.*;
import java.util.*;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.treino.spi.ITreinoDemonstracaoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor.QuadroProfessoresSincronizador;
@Configuration @Profile("desenvolvimento & !producao")
public class TreinosDemonstracaoConfiguracao {
    /** Os exemplos usam professores reais do quadro (profissionais ativos), para que possam ser avaliados nele. */
    @Bean ITreinoDemonstracaoRepositorio treinosDemonstracao(JdbcTemplate banco,QuadroProfessoresSincronizador quadro){
        return (aluno,agora)->{
            long id=Long.parseLong(aluno.toString());
            quadro.sincronizarTodos();
            var professores=banco.queryForList("select p.PRO_ID from PRO_PROFESSOR p join PRF_PROFISSIONAL f on f.PRF_ID=p.PRF_ID where f.PRF_SITUACAO='ATIVO' order by p.PRO_ID",Long.class);
            if(professores.isEmpty()) throw new IllegalStateException("Nenhum profissional ativo cadastrado para os treinos de demonstração");
            // Exemplos antigos, de professores fictícios fora do quadro, passam a profissionais reais enquanto ninguém os avaliou.
            var antigos=banco.queryForList("select t.TRN_ID from TRN_TREINO t join PRO_PROFESSOR p on p.PRO_ID=t.PRO_ID where t.ALU_ID=? and t.TRN_DEMONSTRACAO=true and p.PRF_ID is null and not exists (select 1 from AVP_AVALIACAO_PROFESSOR a where a.TRN_ID=t.TRN_ID) and not exists (select 1 from VAT_TREINO_AVALIADO v where v.TRN_ID=t.TRN_ID) order by t.TRN_ID",Long.class,id);
            for(int i=0;i<antigos.size();i++) banco.update("update TRN_TREINO set PRO_ID=? where TRN_ID=?",professores.get((int)((id+i)%professores.size())),antigos.get(i));
            if(Objects.requireNonNull(banco.queryForObject("select count(*) from TRN_TREINO where ALU_ID=? and TRN_DEMONSTRACAO=true",Long.class,id))>0) return;
            for(int i=0;i<3;i++){
                var inicio=agora.atZone(ZoneId.of("America/Sao_Paulo")).minusDays(2L*(i+1)).withHour(8+i).withMinute(0).withSecond(0).withNano(0).toInstant();
                banco.update("insert into TRN_TREINO(ALU_ID,PRO_ID,TRN_DESCRICAO,TRN_INICIO,TRN_TERMINO,TRN_CONCLUIDO,TRN_DEMONSTRACAO) values (?,?,?,?,?,true,true)",id,professores.get(i==2 && professores.size()>1?1:0),"Treino de demonstração "+(i+1),inicio,inicio.plusSeconds(3600));
            }
        };
    }
}
