package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.personal.PersonalIdentificador;

/** Iterator (Arthur): o histórico é percorrido sem expor a lista e sem laços com índice. */
class PercursoDeAvaliacoesTest {

    private static AvaliacaoFisica avaliacao(String id, String data, Optional<String> cintura) {
        var medidas = cintura.map(valor -> List.of(new MedidaCorporal(IndicadorFisico.CINTURA, new BigDecimal(valor))))
                .orElse(List.of());
        return new AvaliacaoFisica(Optional.of(new AvaliacaoFisicaIdentificador(id)), new AlunoIdentificador("1"),
                new PersonalIdentificador("1"), LocalDate.parse(data), new BigDecimal("80"), new BigDecimal("175"),
                medidas, SituacaoAvaliacao.VALIDA, 1, Optional.empty(), Instant.parse("2026-01-01T00:00:00Z"));
    }

    // Fora de ordem de propósito: o histórico ordena por data.
    private final HistoricoDeAvaliacao historico = new HistoricoDeAvaliacao(List.of(
            avaliacao("3", "2026-09-01", Optional.of("88")),
            avaliacao("1", "2026-05-01", Optional.of("92")),
            avaliacao("2", "2026-07-01", Optional.empty())));

    private static List<String> datas(Iterable<AvaliacaoFisica> percurso) {
        var datas = new ArrayList<String>();
        for (var avaliacao : percurso) {
            datas.add(avaliacao.getData().toString());
        }
        return datas;
    }

    @Test
    void percorreEmOrdemCronologica() {
        assertEquals(List.of("2026-05-01", "2026-07-01", "2026-09-01"), datas(historico));
    }

    @Test
    void percorreDaMaisRecenteParaAMaisAntiga() {
        assertEquals(List.of("2026-09-01", "2026-07-01", "2026-05-01"), datas(historico.doMaisRecente()));
    }

    @Test
    void pulaAvaliacoesQueNaoMediramOIndicador() {
        assertEquals(List.of("2026-05-01", "2026-09-01"), datas(historico.comValorDe(IndicadorFisico.CINTURA)));
        assertEquals(2, historico.pontos(IndicadorFisico.CINTURA).size());
    }

    @Test
    void regrasDoHistoricoUsamOsPercursos() {
        var recente = historico.buscarMaisRecente();
        assertEquals(LocalDate.parse("2026-07-01"), historico.buscarAnteriorA(recente).getData());
        assertEquals(LocalDate.parse("2026-09-01"), historico.buscarMaisRecenteCom(IndicadorFisico.CINTURA).getData());
        assertFalse(historico.existeAvaliacaoCom(IndicadorFisico.BRACO));
    }

    @Test
    void iteradorEsgotadoAvisaComExcecao() {
        var percurso = historico.comValorDe(IndicadorFisico.BRACO).iterator();
        assertFalse(percurso.hasNext());
        assertThrows(NoSuchElementException.class, percurso::next);
    }
}
