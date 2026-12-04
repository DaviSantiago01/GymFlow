package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino;

import java.time.Instant;
import java.util.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
public record ConviteGrupo(Optional<Long> identificador,AlunoIdentificador aluno,SituacaoConviteGrupo situacao,Instant envio,Optional<Instant> resposta) {
    public ConviteGrupo {Objects.requireNonNull(identificador);Objects.requireNonNull(aluno);Objects.requireNonNull(situacao);Objects.requireNonNull(envio);Objects.requireNonNull(resposta);}
    // Padrão State: as transições são delegadas à situação atual (SituacaoConviteGrupo).
    public ConviteGrupo responder(AlunoIdentificador autor,boolean aceitar,Instant agora){
        if(!aluno.equals(autor))throw new NaoAutorizadoExcecao("Somente o destinatário pode responder ao convite");
        Objects.requireNonNull(agora);
        return aceitar?situacao.aceitar(this,agora):situacao.recusar(this,agora);
    }
    public ConviteGrupo cancelar(Instant agora){return situacao.cancelar(this,Objects.requireNonNull(agora));}
    /** Usado pelos estados de {@link SituacaoConviteGrupo} para fazer a transição. */
    ConviteGrupo passarPara(SituacaoConviteGrupo nova,Instant agora){return new ConviteGrupo(identificador,aluno,nova,envio,Optional.of(agora));}
}
