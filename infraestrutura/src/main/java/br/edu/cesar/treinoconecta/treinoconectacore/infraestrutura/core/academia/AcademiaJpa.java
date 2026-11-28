package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.academia;

import org.jspecify.annotations.Nullable;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.academia.Academia;
import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.*;
@Entity @Table(name="ACD_ACADEMIA")
public class AcademiaJpa implements IAgregadoJpa<Academia> {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="ACD_ID") private @Nullable Long identificador;
    @Column(name="ACD_NOME",nullable=false,length=100) private String nome;
    protected AcademiaJpa(){}
    public AcademiaJpa(@Nullable Long identificador, String nome){this.identificador=identificador;this.nome=nome;}
    public Long getIdentificador(){return java.util.Objects.requireNonNull(identificador);} public String getNome(){return nome;}
}
