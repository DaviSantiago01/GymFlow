package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor;

import java.util.*;
import org.apache.commons.lang3.Validate;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import dev.sauloaraujo.d5.framework.dominio.IAgregado;
/**
 * Perfil avaliável de um professor. Todo perfil real pertence a um profissional do cadastro oficial da equipe;
 * só os exemplos de demonstração antigos ficam sem profissional e não aparecem no quadro.
 */
public record Professor(Optional<ProfessorIdentificador> identificador, Optional<ProfissionalIdentificador> profissional,
        String nome, String especialidade, String biografia, boolean demonstracao) implements IAgregado<ProfessorIdentificador> {
    public Professor {
        Objects.requireNonNull(identificador); Objects.requireNonNull(profissional); Validate.notBlank(nome,"Nome obrigatório");
        Objects.requireNonNull(especialidade); Objects.requireNonNull(biografia);
        Validate.isTrue(nome.length()<=100 && especialidade.length()<=120 && biografia.length()<=1000,"Perfil muito longo");
        Validate.isTrue(!(demonstracao && profissional.isPresent()),"Perfil de demonstração não pertence a um profissional");
    }
    /** Cria o perfil de um profissional cadastrado; especialidades vêm do próprio cadastro. */
    public static Professor perfilDe(ProfissionalIdentificador profissional,String nome) {
        return new Professor(Optional.empty(),Optional.of(Objects.requireNonNull(profissional)),nome,"","",false);
    }
    /** O perfil acompanha o nome do profissional no cadastro da equipe. */
    public Professor renomear(String novoNome) {
        Validate.validState(profissional.isPresent(),"Só perfis do cadastro da equipe acompanham o nome do profissional");
        return new Professor(identificador,profissional,novoNome,especialidade,biografia,demonstracao);
    }
    public Optional<ProfessorIdentificador> getIdentificador() { return identificador; }
}
