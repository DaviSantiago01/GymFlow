package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;
import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

/** Base dos repositórios em memória usados nos cenários BDD. Faz o papel do banco, sem simular o domínio. */
public abstract class RepositorioMemoria<I extends IIdentificador, A extends IAgregado<I>> implements IAgregadoRepositorio<I, A> {
    protected final Map<I, A> registros = new LinkedHashMap<>();
    private long sequencia;

    /** Devolve uma cópia do agregado com o número que o banco atribuiria. */
    protected abstract A identificar(A agregado, long numero);

    /** Gancho para numerar entidades internas que ainda não têm identificador. */
    protected A preparar(A agregado) {
        return agregado;
    }

    @Override
    public A incluir(A agregado) {
        var novo = agregado.getIdentificador().isPresent() ? agregado : identificar(agregado, ++sequencia);
        novo = preparar(novo);
        registros.put(novo.getIdentificador().orElseThrow(), novo);
        return novo;
    }

    @Override
    public boolean existePorIdentificador(I identificador) {
        return registros.containsKey(identificador);
    }

    @Override
    public A buscarPorIdentificador(I identificador) {
        var agregado = registros.get(Objects.requireNonNull(identificador));
        if (agregado == null) throw new AgregadoInexistenteExcecao("Registro " + identificador + " inexistente");
        return agregado;
    }

    public A bloquear(I identificador) {
        return buscarPorIdentificador(identificador);
    }

    @Override
    public void alterar(A agregado) {
        var identificador = agregado.getIdentificador().orElseThrow();
        buscarPorIdentificador(identificador);
        registros.put(identificador, preparar(agregado));
    }

    @Override
    public void excluir(I identificador) {
        buscarPorIdentificador(identificador);
        registros.remove(identificador);
    }

    public List<A> todos() {
        return new ArrayList<>(registros.values());
    }
}
