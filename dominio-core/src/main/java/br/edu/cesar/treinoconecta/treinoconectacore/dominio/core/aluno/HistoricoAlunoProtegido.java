package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno;

import java.time.Instant;
import java.util.Objects;

import org.apache.commons.lang3.Validate;

import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.spi.IHistoricoAlunoRepositorio;

/**
 * Padrão Proxy (proxy de proteção).
 * <p>
 * Fica na frente do repositório real do histórico de alterações (F005, RN011) e tem a mesma interface dele, então o
 * serviço do aluno nem percebe a troca. Antes de deixar passar um registro, o proxy confere o que o banco não perdoa:
 * descrição e responsável preenchidos e dentro do tamanho das colunas. Uma descrição longa demais, como a de um
 * bloqueio com motivo extenso, é encurtada aqui em vez de derrubar a operação inteira na hora de gravar.
 */
public final class HistoricoAlunoProtegido implements IHistoricoAlunoRepositorio {
    public static final int TAMANHO_DESCRICAO = 250;
    public static final int TAMANHO_RESPONSAVEL = 100;
    private static final String RETICENCIAS = "...";

    private final IHistoricoAlunoRepositorio real;

    public HistoricoAlunoProtegido(IHistoricoAlunoRepositorio real) {
        this.real = Objects.requireNonNull(real);
    }

    @Override
    public void registrar(AlunoIdentificador aluno, TipoAlteracaoAluno tipo, String descricao, String responsavel,
            Instant instante) {
        Objects.requireNonNull(aluno);
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(instante);
        Validate.notBlank(descricao, "O histórico do aluno exige uma descrição");
        Validate.notBlank(responsavel, "O histórico do aluno exige o responsável pela alteração");
        real.registrar(aluno, tipo, encurtar(descricao.strip(), TAMANHO_DESCRICAO),
                encurtar(responsavel.strip(), TAMANHO_RESPONSAVEL), instante);
    }

    static String encurtar(String texto, int limite) {
        if (texto.length() <= limite) {
            return texto;
        }
        return texto.substring(0, limite - RETICENCIAS.length()).stripTrailing() + RETICENCIAS;
    }
}
