package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.treino;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Treinos de demonstração antigos apontavam para professores fictícios, que não fazem parte do quadro (F017 RN006).
 * Esta carga de desenvolvimento passa cada um deles a um profissional real e ativo, levando junto a avaliação que o
 * aluno já tenha feito. Assim, avaliar um treino de demonstração sempre atualiza as médias do quadro.
 */
@Component
@Profile("desenvolvimento & !producao")
public class RealocacaoTreinosDemonstracao {
    private static final String COLUNAS = "AVP_ID,ALU_ID,PRO_ID,AVP_AUXILIO,AVP_PONTUALIDADE,AVP_POSTURA,AVP_DIDATICA,"
            + "AVP_ADEQUACAO,AVP_COMENTARIO,AVP_CRIACAO,AVP_ATUALIZACAO,TRN_ID";
    private final JdbcTemplate banco;

    public RealocacaoTreinosDemonstracao(JdbcTemplate banco) {
        this.banco = Objects.requireNonNull(banco);
    }

    /** Roda depois da sincronização do quadro, que garante um perfil para cada profissional. */
    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void realocarTodos() {
        realocar(Optional.empty());
    }

    /** Perfis do quadro: profissionais ativos do cadastro da equipe, em ordem estável. */
    public List<Long> professoresDoQuadro() {
        return banco.queryForList("select p.PRO_ID from PRO_PROFESSOR p join PRF_PROFISSIONAL f on f.PRF_ID=p.PRF_ID "
                + "where f.PRF_SITUACAO='ATIVO' order by p.PRO_ID", Long.class).stream().map(Objects::requireNonNull).toList();
    }

    /** Devolve quantos treinos mudaram de professor. */
    @Transactional
    public int realocar(Optional<Long> aluno) {
        var professores = professoresDoQuadro();
        if (professores.isEmpty()) return 0;
        var consulta = "select t.TRN_ID,t.ALU_ID from TRN_TREINO t join PRO_PROFESSOR p on p.PRO_ID=t.PRO_ID "
                + "where t.TRN_DEMONSTRACAO=true and p.PRF_ID is null" + (aluno.isPresent() ? " and t.ALU_ID=?" : "")
                + " order by t.ALU_ID,t.TRN_ID";
        var antigos = aluno.isPresent() ? banco.queryForList(consulta, aluno.get()) : banco.queryForList(consulta);
        var posicao = new HashMap<Long, Integer>();
        for (var linha : antigos) {
            long treino = ((Number) Objects.requireNonNull(linha.get("TRN_ID"))).longValue();
            long dono = ((Number) Objects.requireNonNull(linha.get("ALU_ID"))).longValue();
            int i = posicao.merge(dono, 1, Integer::sum) - 1;
            trocarProfessor(treino, professores.get((int) ((dono + i) % professores.size())));
        }
        return antigos.size();
    }

    /** A avaliação referencia o treino junto com o professor; por isso sai e volta, com o mesmo identificador. */
    private void trocarProfessor(long treino, long professor) {
        var avaliacoes = banco.queryForList("select " + COLUNAS + " from AVP_AVALIACAO_PROFESSOR where TRN_ID=?", treino);
        banco.update("delete from AVP_AVALIACAO_PROFESSOR where TRN_ID=?", treino);
        banco.update("update TRN_TREINO set PRO_ID=? where TRN_ID=?", professor, treino);
        for (var a : avaliacoes) {
            banco.update("insert into AVP_AVALIACAO_PROFESSOR(" + COLUNAS + ") values (?,?,?,?,?,?,?,?,?,?,?,?)",
                    a.get("AVP_ID"), a.get("ALU_ID"), professor, a.get("AVP_AUXILIO"), a.get("AVP_PONTUALIDADE"),
                    a.get("AVP_POSTURA"), a.get("AVP_DIDATICA"), a.get("AVP_ADEQUACAO"), a.get("AVP_COMENTARIO"),
                    a.get("AVP_CRIACAO"), a.get("AVP_ATUALIZACAO"), treino);
        }
    }
}
