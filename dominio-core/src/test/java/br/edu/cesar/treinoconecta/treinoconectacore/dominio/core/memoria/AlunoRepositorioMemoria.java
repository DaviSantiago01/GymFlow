package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Aluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Email;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IAlunoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.ICredencialRepositorio;

public final class AlunoRepositorioMemoria extends RepositorioMemoria<AlunoIdentificador, Aluno>
        implements IAlunoRepositorio, ICredencialRepositorio {
    private final Map<String, String> senhas = new HashMap<>();

    @Override
    protected Aluno identificar(Aluno a, long numero) {
        return new Aluno(Optional.of(new AlunoIdentificador(String.valueOf(numero))), a.getUsuario(), a.getNome(), a.getAcademia(),
                a.getCpf(), a.getNascimento(), a.getEmail(), a.getTelefone(), a.getEndereco(), a.getResponsavel(), a.isAtivo(),
                a.getBloqueio());
    }

    @Override
    public boolean existePorUsuario(String usuario) {
        return registros.values().stream().anyMatch(a -> a.getUsuario().equals(usuario));
    }

    @Override
    public Aluno buscarPorUsuario(String usuario) {
        return registros.values().stream().filter(a -> a.getUsuario().equals(usuario)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Aluno inexistente"));
    }

    @Override
    public Aluno bloquearPorUsuario(String usuario) {
        return buscarPorUsuario(usuario);
    }

    @Override
    public boolean existePorCpf(Cpf cpf, Optional<AlunoIdentificador> ignorado) {
        return registros.values().stream().anyMatch(a -> a.getCpf().equals(Optional.of(cpf)) && !a.getIdentificador().equals(ignorado));
    }

    @Override
    public boolean existePorEmail(Email email, Optional<AlunoIdentificador> ignorado) {
        return registros.values().stream().anyMatch(a -> a.getEmail().equals(Optional.of(email)) && !a.getIdentificador().equals(ignorado));
    }

    @Override
    public void excluirDefinitivamente(AlunoIdentificador identificador) {
        senhas.remove(buscarPorIdentificador(identificador).getUsuario());
        registros.remove(identificador);
    }

    /** No banco a credencial fica em outra tabela e com a senha protegida; aqui basta saber que foi criada. */
    @Override
    public void incluir(String usuario, String senha) {
        senhas.put(usuario, senha);
    }

    public boolean possuiCredencial(String usuario) {
        return senhas.containsKey(usuario);
    }
}
