package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import io.cucumber.java.Before;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Quando;

/** Passos de data e hora compartilhados pelas funcionalidades do MVP. */
public class RelogioStepDefinitions {
    @Before
    public void reiniciar() {
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante("01/11/2026", "08:00"));
    }

    @Dado("que hoje é {word} e são {word}")
    public void hoje(String data, String hora) {
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante(data, hora));
    }

    @Quando("o horário atual passa a ser {word} às {word}")
    public void avancar(String data, String hora) {
        RelogioMemoria.ACADEMIA.ajustar(RelogioMemoria.instante(data, hora));
    }
}
