package db.migration;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.TimeZone;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

/**
 * Até a V13, o Hibernate convertia os horários das colunas TIME do fuso da JVM para UTC (hibernate.jdbc.time_zone), e
 * uma disponibilidade das 14h às 21h em Brasília virava 17h às 00h, o que fere CK_DSP_HORARIO. As entidades passaram a
 * gravar o horário local sem conversão; esta migração desfaz o deslocamento dos registros gravados antes.
 *
 * Os registros inseridos diretamente por SQL (cenário de demonstração e testes) já estavam no horário local. Eles são
 * reconhecidos porque, desfeito o deslocamento, cairiam fora do funcionamento da academia (das 6h às 22h) e ficam como
 * estão.
 */
public class V14__horarios_locais_sem_fuso extends BaseJavaMigration {
    private static final LocalTime ABERTURA = LocalTime.of(6, 0);
    private static final LocalTime FECHAMENTO = LocalTime.of(22, 0);

    @Override
    public void migrate(Context contexto) throws SQLException {
        int deslocamento = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 1000;
        if (deslocamento == 0) return;
        var conexao = contexto.getConnection();
        corrigir(conexao, "DSP_DISPONIBILIDADE_PROFISSIONAL", "DSP_ID", "DSP_INICIO", "DSP_FIM", deslocamento);
        corrigir(conexao, "AUL_AULA", "AUL_ID", "AUL_INICIO", "AUL_FIM", deslocamento);
    }

    private static void corrigir(Connection conexao, String tabela, String chave, String inicio, String fim, int deslocamento)
            throws SQLException {
        var consulta = "SELECT " + chave + ", " + inicio + ", " + fim + " FROM " + tabela;
        var alteracao = "UPDATE " + tabela + " SET " + inicio + " = ?, " + fim + " = ? WHERE " + chave + " = ?";
        try (var leitura = conexao.prepareStatement(consulta); var registros = leitura.executeQuery();
                var escrita = conexao.prepareStatement(alteracao)) {
            while (registros.next()) {
                var localInicio = registros.getObject(2, LocalTime.class).plusSeconds(deslocamento);
                var localFim = registros.getObject(3, LocalTime.class).plusSeconds(deslocamento);
                boolean gravadoComFuso = !localInicio.isBefore(ABERTURA) && localInicio.isBefore(localFim)
                        && !localFim.isAfter(FECHAMENTO);
                if (!gravadoComFuso) continue;
                escrita.setObject(1, localInicio);
                escrita.setObject(2, localFim);
                escrita.setLong(3, registros.getLong(1));
                escrita.addBatch();
            }
            escrita.executeBatch();
        }
    }
}
