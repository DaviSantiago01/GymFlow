package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class GradeHorariosTest {
    @Test
    void diaUtilTemFaixasDeUmaHoraDas6As22() {
        var faixas = GradeHorarios.faixas(LocalDate.of(2026, 11, 6), List.of());
        assertEquals(16, faixas.size());
        assertEquals(LocalTime.of(6, 0), faixas.getFirst());
        assertEquals(LocalTime.of(21, 0), faixas.getLast());
    }

    @Test
    void sabadoEDomingoTemFuncionamentoReduzido() {
        assertEquals(List.of(LocalTime.of(8, 0), LocalTime.of(9, 0), LocalTime.of(10, 0), LocalTime.of(11, 0), LocalTime.of(12, 0),
                LocalTime.of(13, 0)), GradeHorarios.faixas(LocalDate.of(2026, 11, 7), List.of()));
        assertEquals(4, GradeHorarios.faixas(LocalDate.of(2026, 11, 8), List.of()).size());
    }

    @Test
    void aulaFicaNaFaixaDaHoraEmQueComecaENenhumaAulaFicaEscondida() {
        assertEquals(LocalTime.of(9, 0), GradeHorarios.faixaDe(LocalTime.of(9, 30)));
        var domingo = GradeHorarios.faixas(LocalDate.of(2026, 11, 8), List.of(LocalTime.of(18, 15)));
        assertEquals(5, domingo.size());
        assertEquals(LocalTime.of(18, 0), domingo.getLast());
    }
}
