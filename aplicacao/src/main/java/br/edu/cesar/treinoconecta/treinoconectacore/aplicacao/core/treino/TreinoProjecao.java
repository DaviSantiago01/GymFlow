package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.treino;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.Treino;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
/** Treino do histórico do aluno; professorModalidades vêm do cadastro do profissional que conduziu o treino. */
public record TreinoProjecao(String identificador,String professor,String professorNome,List<String> professorModalidades,String descricao,Instant inicio,Instant termino,boolean demonstracao,Optional<String> avaliacao,boolean jaAvaliou) implements IProjecao<Treino> {
    public TreinoProjecao { professorModalidades=List.copyOf(professorModalidades); }
    public TreinoProjecao(Long id,Long professor,String professorNome,String descricao,Instant inicio,Instant termino,boolean demonstracao,@Nullable Long avaliacao,boolean jaAvaliou){this(id.toString(),professor.toString(),professorNome,List.of(),descricao,inicio,termino,demonstracao,Optional.ofNullable(avaliacao).map(Object::toString),jaAvaliou);}
    public TreinoProjecao comModalidades(List<String> modalidades){return new TreinoProjecao(identificador,professor,professorNome,modalidades,descricao,inicio,termino,demonstracao,avaliacao,jaAvaliou);}
}
