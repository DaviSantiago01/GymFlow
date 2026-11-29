package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.List;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;

/** Usuário logado no cenário. */
public final class SegurancaMemoria implements ISegurancaServico {
    private String usuario;
    private List<String> autorizacoes = List.of();

    public void autenticar(String usuario, String... autorizacoes) {
        this.usuario = usuario;
        this.autorizacoes = List.of(autorizacoes);
    }

    public void autenticarAluno(String usuario) {
        autenticar(usuario, "USUARIO");
    }

    @Override
    public String getUsuario() {
        if (usuario == null) throw new NaoAutenticadoExcecao("Nenhum usuário autenticado");
        return usuario;
    }

    @Override
    public List<String> getAutorizacoes() {
        getUsuario();
        return autorizacoes;
    }
}
