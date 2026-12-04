package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;

/**
 * Padrão State (F018, convite de presença em um treino do grupo).
 * <p>
 * Cada situação decide as transições que aceita (RN05 a RN08):
 * <ul>
 * <li>{@link #PENDENTE} pode ser confirmado ou recusado até o prazo, expira no prazo e pode ser cancelado;</li>
 * <li>{@link #CONFIRMADO} ocupa vaga na aula, pode ter a presença cancelada pelo aluno e ser cancelado junto com o
 * treino;</li>
 * <li>{@link #RECUSADO}, {@link #EXPIRADO} e {@link #CANCELADO} são finais.</li>
 * </ul>
 * O {@link ConviteTreino} é o contexto: confere quem pede a transição e delega o resto à situação atual.
 */
public enum SituacaoConviteTreino {
    PENDENTE {
        @Override SituacaoConviteTreino noInstante(Instant prazo, Instant agora) {
            return agora.isBefore(prazo) ? this : EXPIRADO;
        }
        @Override ConviteTreino responder(ConviteTreino convite, boolean confirmar, Instant prazo, Instant agora) {
            if (noInstante(prazo, agora) != this) return EXPIRADO.responder(convite, confirmar, prazo, agora);
            return convite.passarPara(confirmar ? CONFIRMADO : RECUSADO, agora);
        }
        @Override ConviteTreino expirar(ConviteTreino convite, Instant prazo, Instant agora) {
            return noInstante(prazo, agora) == this ? convite : convite.passarPara(EXPIRADO);
        }
        @Override ConviteTreino cancelar(ConviteTreino convite, Instant agora, String causa) {
            return convite.cancelado(agora, causa);
        }
    },
    CONFIRMADO {
        @Override ConviteTreino cancelarPresenca(ConviteTreino convite, Instant inicio, Instant agora) {
            if (agora.isAfter(inicio.minusSeconds(3600)))
                throw new IllegalStateException("A presença só pode ser cancelada até uma hora antes do treino");
            return cancelar(convite, agora, "DESISTENCIA");
        }
        @Override ConviteTreino cancelar(ConviteTreino convite, Instant agora, String causa) {
            return convite.cancelado(agora, causa);
        }
        @Override public boolean ocupaVaga() {
            return true;
        }
    },
    RECUSADO,
    EXPIRADO,
    CANCELADO;

    public static final String NAO_PENDENTE = "Convite já respondido, cancelado ou prazo encerrado";
    public static final String SEM_PRESENCA = "Não existe presença confirmada para cancelar";

    /** A situação vista no instante informado: só o pendente muda sozinho, ao chegar o prazo. */
    SituacaoConviteTreino noInstante(Instant prazo, Instant agora) {
        return this;
    }

    ConviteTreino responder(ConviteTreino convite, boolean confirmar, Instant prazo, Instant agora) {
        throw new IllegalStateException(NAO_PENDENTE);
    }

    ConviteTreino cancelarPresenca(ConviteTreino convite, Instant inicio, Instant agora) {
        throw new IllegalStateException(SEM_PRESENCA);
    }

    /** Só o pendente expira. */
    ConviteTreino expirar(ConviteTreino convite, Instant prazo, Instant agora) {
        return convite;
    }

    /** Recusados, expirados e cancelados permanecem como estão (RN08). */
    ConviteTreino cancelar(ConviteTreino convite, Instant agora, String causa) {
        return convite;
    }

    /** Presença confirmada, que ocupa uma vaga na aula do treino (RN09). */
    public boolean ocupaVaga() {
        return false;
    }
}
