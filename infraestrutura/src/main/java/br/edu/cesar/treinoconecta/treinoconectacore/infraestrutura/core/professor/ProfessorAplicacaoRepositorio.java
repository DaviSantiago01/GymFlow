package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor;

import java.util.*;
import org.springframework.data.domain.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.professor.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.professor.spi.IProfessorAplicacaoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorIdentificador;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
public final class ProfessorAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<ProfessorProjecao,ProfessorOrdenacao,ProfessorConsulta> implements IProfessorAplicacaoRepositorio {
    private final IProfessorRepositorioJpa jpa;
    public ProfessorAplicacaoRepositorio(IProfessorRepositorioJpa jpa) { this.jpa=Objects.requireNonNull(jpa); }
    protected Page<ProfessorProjecao> pesquisar(ProfessorConsulta consulta,Pageable pagina) {
        var resultado=jpa.pesquisar(paraLike(consulta.getBusca()),PageRequest.of(pagina.getPageNumber(),pagina.getPageSize(),pagina.getSort().isSorted()?pagina.getSort():Sort.by("nome").and(Sort.by("identificador"))));
        var perfis=ModalidadesProfessores.dos(jpa,resultado.getContent().stream().map(ProfessorProjecao::identificador).toList());
        return resultado.map(p->comModalidades(p,perfis));
    }
    protected String paraPropriedadeOrdenacao(ProfessorOrdenacao ordenacao) { return "identificador"; }
    public ProfessorProjecao detalhe(ProfessorIdentificador id) {
        var projecao=jpa.detalhe(Long.valueOf(id.toString())).orElseThrow(()->new NoSuchElementException("Professor inexistente"));
        return comModalidades(projecao,ModalidadesProfessores.dos(jpa,List.of(projecao.identificador())));
    }
    /** Perfis do cadastro mostram as modalidades do profissional; exemplos antigos mantêm a especialidade gravada. */
    private static ProfessorProjecao comModalidades(ProfessorProjecao p,Map<String,ModalidadesProfessores.Perfil> perfis) {
        var perfil=perfis.get(p.identificador());
        return perfil==null?p:p.comModalidades(perfil.resumo(),perfil.modalidades());
    }
}
