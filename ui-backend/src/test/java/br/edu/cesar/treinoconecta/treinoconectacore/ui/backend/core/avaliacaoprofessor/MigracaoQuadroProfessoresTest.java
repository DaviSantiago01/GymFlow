package br.edu.cesar.treinoconecta.treinoconectacore.ui.backend.core.avaliacaoprofessor;

import com.zaxxer.hikari.HikariDataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** A V17 liga os perfis antigos ao cadastro de profissionais e cria o perfil de quem ainda não tinha. */
class MigracaoQuadroProfessoresTest {
    @Test void ligaPerfisPeloNomeECriaOsQueFaltam() throws Exception {
        try(var fonte=new HikariDataSource()) {
            fonte.setJdbcUrl("jdbc:h2:mem:migracao-quadro;DB_CLOSE_DELAY=-1");fonte.setUsername("sa");fonte.setPassword("");
            Flyway.configure().dataSource(fonte).locations("classpath:db/migration").target("16").load().migrate();
            try(var conexao=fonte.getConnection();var sql=conexao.createStatement()) {
                sql.executeUpdate("insert into PRF_PROFISSIONAL(PRF_ID,PRF_NOME,PRF_CPF,PRF_CREF,PRF_CONTATO,PRF_PROFESSOR,PRF_PERSONAL_TRAINER,PRF_SITUACAO) values"
                        +"(1,'Bruno Almeida','52998224725','012345-G/PE','c',true,false,'ATIVO'),(2,'Renata Queiroz','39053344705','094572-G/PE','c',true,false,'ATIVO')");
                sql.executeUpdate("insert into PRO_PROFESSOR(PRO_ID,PRO_NOME,PRO_ESPECIALIDADE,PRO_BIOGRAFIA,PRO_DEMONSTRACAO) values"
                        +"(10,'Bruno Almeida','Musculação','Perfil antigo',false),(11,'Bruno Almeida','Musculação','Cópia',false),(12,'Carlos Lima','Treino','Exemplo',true)");
                Flyway.configure().dataSource(fonte).locations("classpath:db/migration").load().migrate();
                assertEquals(1L,valor(sql,"select PRF_ID from PRO_PROFESSOR where PRO_ID=10"));
                assertNull(valor(sql,"select PRF_ID from PRO_PROFESSOR where PRO_ID=11"));
                assertNull(valor(sql,"select PRF_ID from PRO_PROFESSOR where PRO_ID=12"));
                assertEquals("Renata Queiroz",valor(sql,"select PRO_NOME from PRO_PROFESSOR where PRF_ID=2"));
                assertEquals(4L,valor(sql,"select count(*) from PRO_PROFESSOR"));
            }
        }
    }
    static Object valor(java.sql.Statement sql,String consulta) throws Exception {
        try(var resultado=sql.executeQuery(consulta)){assertTrue(resultado.next());var v=resultado.getObject(1);return v instanceof Number n?Long.valueOf(n.longValue()):v;}
    }
}
