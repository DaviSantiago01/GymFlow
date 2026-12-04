package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;

/**
 * Padrão State (F018, convite para entrar no grupo).
 * <p>
 * Só o convite {@link #PENDENTE} pode ser aceito, recusado ou cancelado; {@link #ACEITO}, {@link #RECUSADO} e
 * {@link #CANCELADO} são finais. O {@link ConviteGrupo} é o contexto e delega as transições à situação atual.
 */
public enum SituacaoConviteGrupo {
    PENDENTE {
        @Override ConviteGrupo aceitar(ConviteGrupo convite, Instant agora) {
            return convite.passarPara(ACEITO, agora);
        }
        @Override ConviteGrupo recusar(ConviteGrupo convite, Instant agora) {
            return convite.passarPara(RECUSADO, agora);
        }
        @Override ConviteGrupo cancelar(ConviteGrupo convite, Instant agora) {
            return convite.passarPara(CANCELADO, agora);
        }
        @Override public boolean aguardaResposta() {
            return true;
        }
    },
    ACEITO,
    RECUSADO,
    CANCELADO;

    public static final String JA_RESPONDIDO = "Convite já respondido ou cancelado";

    ConviteGrupo aceitar(ConviteGrupo convite, Instant agora) {
        throw new IllegalStateException(JA_RESPONDIDO);
    }

    ConviteGrupo recusar(ConviteGrupo convite, Instant agora) {
        throw new IllegalStateException(JA_RESPONDIDO);
    }

    /** Um convite já respondido ou cancelado continua como está. */
    ConviteGrupo cancelar(ConviteGrupo convite, Instant agora) {
        return convite;
    }

    /** Convite que ainda espera a resposta do destinatário. */
    public boolean aguardaResposta() {
        return false;
    }
}
