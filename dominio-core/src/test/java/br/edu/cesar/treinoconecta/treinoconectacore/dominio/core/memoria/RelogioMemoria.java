package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ParametrosAcademia;

/** Relógio que o cenário pode avançar. As datas dos cenários estão no fuso da academia. */
public final class RelogioMemoria extends Clock {
    /** Uma única instância, porque os serviços de cada cenário são criados antes dos passos que ajustam a hora. */
    public static final RelogioMemoria ACADEMIA = new RelogioMemoria();
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Instant agora = Instant.EPOCH;

    private RelogioMemoria() {
    }

    public static Instant instante(String data, String hora) {
        return LocalDate.parse(data, DATA).atTime(LocalTime.parse(hora)).atZone(ParametrosAcademia.FUSO).toInstant();
    }

    public static LocalDate data(String data) {
        return LocalDate.parse(data, DATA);
    }

    public static String hora(Instant instante) {
        return LocalTime.ofInstant(instante, ParametrosAcademia.FUSO).toString();
    }

    public void ajustar(Instant agora) {
        this.agora = agora;
    }

    @Override
    public Instant instant() {
        return agora;
    }

    @Override
    public ZoneId getZone() {
        return ParametrosAcademia.FUSO;
    }

    @Override
    public Clock withZone(ZoneId zona) {
        return Clock.fixed(agora, zona);
    }
}
