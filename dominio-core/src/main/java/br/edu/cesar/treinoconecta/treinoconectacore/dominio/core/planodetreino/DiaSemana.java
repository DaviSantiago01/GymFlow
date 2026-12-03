package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino;

public enum DiaSemana {
    SEGUNDA("segunda-feira"), TERCA("terça-feira"), QUARTA("quarta-feira"), QUINTA("quinta-feira"),
    SEXTA("sexta-feira"), SABADO("sábado"), DOMINGO("domingo");

    private final String rotulo;

    DiaSemana(String rotulo) {
        this.rotulo = rotulo;
    }

    /** Nome do dia como aparece nas mensagens ao usuário. */
    public String getRotulo() { return rotulo; }
}
