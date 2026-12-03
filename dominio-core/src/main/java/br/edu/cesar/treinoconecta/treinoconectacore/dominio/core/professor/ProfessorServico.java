package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor;

import java.util.*;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.spi.IProfessorRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.*;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
public final class ProfessorServico extends AgregadoServicoAbstrato<ProfessorIdentificador,Professor,AgregadoAutorizacoes<Professor>> {
    private final IProfessorRepositorio professores;
    public ProfessorServico(ISegurancaServico seguranca,IProfessorRepositorio repositorio) {
        super(seguranca,repositorio,"Professor %s existente","Professor %s inexistente");
        this.professores=Objects.requireNonNull(repositorio);
    }
    public AgregadoAutorizacoes<Professor> criarAutorizacoes(Optional<ProfessorIdentificador> id) {
        Objects.requireNonNull(id);
        return new AgregadoAutorizacoes<>(false,getSegurancaServico().possuiAutorizacao("USUARIO"),false,false);
    }
    /**
     * F017 RN006: todo profissional do cadastro da equipe tem um perfil avaliável com o mesmo nome. Ação do sistema,
     * disparada pelo cadastro da equipe (F008); por isso não depende do papel de quem está autenticado.
     */
    public Professor sincronizarComProfissional(ProfissionalIdentificador profissional,String nome) {
        Objects.requireNonNull(profissional); Objects.requireNonNull(nome);
        var existente=professores.buscarPorProfissional(profissional);
        if (existente.isEmpty()) return professores.incluir(Professor.perfilDe(profissional,nome));
        var perfil=existente.get();
        if (perfil.nome().equals(nome)) return perfil;
        var renomeado=perfil.renomear(nome);
        professores.alterar(renomeado);
        return renomeado;
    }
    /** Alinha o quadro a toda a equipe, cobrindo profissionais gravados fora do cadastro (cargas e migrações). */
    public void sincronizarQuadro(Collection<Profissional> equipe) {
        for (var profissional : equipe)
            sincronizarComProfissional(profissional.getIdentificador().orElseThrow(),profissional.getNome());
    }
}
