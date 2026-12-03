package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.professor;

import java.util.List;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.Professor;
import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
/**
 * Perfil do quadro de professores. As modalidades são as especialidades do profissional no cadastro da equipe; sem
 * nenhuma, a especialidade exibida é a classificação dele.
 */
public record ProfessorProjecao(String identificador,String nome,String especialidade,String biografia,boolean demonstracao,
        EstatisticasProfessor estatisticas,List<String> modalidades) implements IProjecao<Professor> {
    public ProfessorProjecao { modalidades=List.copyOf(modalidades); }
    public ProfessorProjecao(Long id,String nome,String especialidade,String biografia,boolean demonstracao,Long quantidade,
            Long auxilio,Long pontualidade,Long postura,Long didatica,Long adequacao) {
        this(id.toString(),nome,especialidade,biografia,demonstracao,EstatisticasProfessor.calcular(quantidade,auxilio,pontualidade,postura,didatica,adequacao),List.of());
    }
    public ProfessorProjecao comModalidades(String especialidade,List<String> modalidades) {
        return new ProfessorProjecao(identificador,nome,especialidade,biografia,demonstracao,estatisticas,modalidades);
    }
}
