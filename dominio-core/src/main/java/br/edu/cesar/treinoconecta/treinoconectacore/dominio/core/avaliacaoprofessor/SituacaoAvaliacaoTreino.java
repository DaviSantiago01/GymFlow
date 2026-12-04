package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.Treino;

/**
 * Padrão State (F017).
 * <p>
 * Situação de um treino do aluno em relação à avaliação do professor. Cada estado decide se o treino aceita uma
 * avaliação (RN003 e RN004):
 * <ul>
 * <li>{@link #AGUARDANDO_CONCLUSAO}: o treino não foi concluído ou ainda não terminou, e não pode ser avaliado;</li>
 * <li>{@link #AVALIAVEL}: o treino concluído ainda não foi avaliado e aceita uma avaliação, passando a
 * {@link #AVALIADO};</li>
 * <li>{@link #AVALIADO}: o treino já recebeu a sua única avaliação, mesmo que ela tenha sido excluída depois.</li>
 * </ul>
 * O {@link AvaliacaoProfessorServico} é o contexto: descobre a situação do treino e pede a ela a avaliação, em vez de
 * testar cada condição antes de criar a avaliação.
 */
public enum SituacaoAvaliacaoTreino {
    AGUARDANDO_CONCLUSAO {
        @Override AvaliacaoProfessor avaliar(Treino treino, NotasAvaliacao notas, Optional<String> comentario, Instant agora) {
            throw new IllegalStateException(NAO_CONCLUIDO);
        }
    },
    AVALIAVEL {
        @Override AvaliacaoProfessor avaliar(Treino treino, NotasAvaliacao notas, Optional<String> comentario, Instant agora) {
            return AvaliacaoProfessor.criar(treino.aluno(), treino.professor(), treino.identificador().orElseThrow(), notas,
                    comentario, agora);
        }
        @Override public boolean podeAvaliar() {
            return true;
        }
    },
    AVALIADO {
        @Override AvaliacaoProfessor avaliar(Treino treino, NotasAvaliacao notas, Optional<String> comentario, Instant agora) {
            throw new IllegalStateException(JA_AVALIADO);
        }
    };

    public static final String NAO_CONCLUIDO = "Somente treinos concluídos podem ser avaliados";
    public static final String JA_AVALIADO = "Você já avaliou este treino. Uma avaliação excluída não pode ser recriada";

    /** Descobre a situação do treino no instante informado. */
    public static SituacaoAvaliacaoTreino de(Treino treino, boolean jaAvaliado, Instant agora) {
        if (!Objects.requireNonNull(treino).concluidoEm(Objects.requireNonNull(agora))) return AGUARDANDO_CONCLUSAO;
        return jaAvaliado ? AVALIADO : AVALIAVEL;
    }

    /** Cria a avaliação do treino, se a situação permitir. */
    abstract AvaliacaoProfessor avaliar(Treino treino, NotasAvaliacao notas, Optional<String> comentario, Instant agora);

    /** Indica se o aluno pode avaliar o treino agora. */
    public boolean podeAvaliar() {
        return false;
    }
}
