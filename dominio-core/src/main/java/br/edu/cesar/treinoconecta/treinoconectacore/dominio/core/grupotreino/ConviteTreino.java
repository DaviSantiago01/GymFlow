package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;
import java.util.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
public record ConviteTreino(Optional<Long> identificador,AlunoIdentificador aluno,SituacaoConviteTreino situacao,Instant criacao,Optional<Instant> resposta,Optional<Instant> cancelamento,Optional<String> motivo) {
    public ConviteTreino {Objects.requireNonNull(identificador);Objects.requireNonNull(aluno);Objects.requireNonNull(situacao);Objects.requireNonNull(criacao);Objects.requireNonNull(resposta);Objects.requireNonNull(cancelamento);Objects.requireNonNull(motivo);}
    // Padrão State: as transições são delegadas à situação atual (SituacaoConviteTreino).
    public SituacaoConviteTreino situacaoEm(Instant prazo,Instant agora){return situacao.noInstante(Objects.requireNonNull(prazo),Objects.requireNonNull(agora));}
    public ConviteTreino expirar(Instant prazo,Instant agora){return situacao.expirar(this,Objects.requireNonNull(prazo),Objects.requireNonNull(agora));}
    public void exigirDestinatario(AlunoIdentificador autor){if(!aluno.equals(autor))throw new NaoAutorizadoExcecao("Somente o destinatário pode alterar sua presença");}
    public ConviteTreino responder(AlunoIdentificador autor,boolean confirmar,Instant prazo,Instant agora){
        exigirDestinatario(autor);
        return situacao.responder(this,confirmar,Objects.requireNonNull(prazo),Objects.requireNonNull(agora));
    }
    public ConviteTreino cancelarPresenca(AlunoIdentificador autor,Instant inicio,Instant agora){
        exigirDestinatario(autor);
        return situacao.cancelarPresenca(this,Objects.requireNonNull(inicio),Objects.requireNonNull(agora));
    }
    public ConviteTreino cancelar(Instant agora,String causa){return situacao.cancelar(this,Objects.requireNonNull(agora),Objects.requireNonNull(causa));}
    /** Presença confirmada, que ocupa uma vaga na aula do treino. */
    public boolean ocupaVaga(){return situacao.ocupaVaga();}
    /** Usados pelos estados de {@link SituacaoConviteTreino} para fazer a transição. */
    ConviteTreino passarPara(SituacaoConviteTreino nova,Instant agora){return new ConviteTreino(identificador,aluno,nova,criacao,Optional.of(agora),cancelamento,motivo);}
    ConviteTreino passarPara(SituacaoConviteTreino nova){return new ConviteTreino(identificador,aluno,nova,criacao,resposta,cancelamento,motivo);}
    ConviteTreino cancelado(Instant agora,String causa){return new ConviteTreino(identificador,aluno,SituacaoConviteTreino.CANCELADO,criacao,resposta,Optional.of(agora),Optional.of(causa));}
}
