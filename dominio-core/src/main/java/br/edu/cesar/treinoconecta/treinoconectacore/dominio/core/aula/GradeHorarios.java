package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.ParametrosRelatorio;

/**
 * Grade de horários de um dia (F013 RN007): faixas de uma hora cobrindo todo o funcionamento da academia — de segunda
 * a sexta das 6h às 22h, aos sábados das 8h às 14h e aos domingos das 8h às 12h. Cada aula fica na faixa da hora em
 * que começa.
 */
public final class GradeHorarios {
    private GradeHorarios() {
    }

    public static LocalTime abertura(DayOfWeek dia) {
        return switch (Objects.requireNonNull(dia)) {
        case SATURDAY, SUNDAY -> ParametrosRelatorio.ABERTURA_FIM_DE_SEMANA;
        default -> ParametrosRelatorio.ABERTURA;
        };
    }

    public static LocalTime fechamento(DayOfWeek dia) {
        return switch (Objects.requireNonNull(dia)) {
        case SATURDAY -> ParametrosRelatorio.FECHAMENTO_SABADO;
        case SUNDAY -> ParametrosRelatorio.FECHAMENTO_DOMINGO;
        default -> ParametrosRelatorio.FECHAMENTO;
        };
    }

    /** Faixa de uma hora em que a aula que começa no horário informado aparece. */
    public static LocalTime faixaDe(LocalTime inicio) {
        return Objects.requireNonNull(inicio).truncatedTo(ChronoUnit.HOURS);
    }

    /**
     * Início de cada faixa do dia, em ordem. Uma aula marcada fora do funcionamento ganha a sua faixa também, para que
     * nenhuma aula aberta fique escondida da grade.
     */
    public static List<LocalTime> faixas(LocalDate data, Collection<LocalTime> iniciosDasAulas) {
        var dia = Objects.requireNonNull(data).getDayOfWeek();
        var faixas = new TreeSet<LocalTime>();
        for (var hora = abertura(dia); hora.isBefore(fechamento(dia)); hora = hora.plusHours(1)) faixas.add(hora);
        for (var inicio : iniciosDasAulas) faixas.add(faixaDe(inicio));
        return List.copyOf(faixas);
    }
}
