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
        var especialidades=especialidades(resultado.getContent());
        return resultado.map(p->comEspecialidade(p,especialidades));
    }
    protected String paraPropriedadeOrdenacao(ProfessorOrdenacao ordenacao) { return "identificador"; }
    public ProfessorProjecao detalhe(ProfessorIdentificador id) {
        var projecao=jpa.detalhe(Long.valueOf(id.toString())).orElseThrow(()->new NoSuchElementException("Professor inexistente"));
        return comEspecialidade(projecao,especialidades(List.of(projecao)));
    }
    /** A especialidade exibida vem do cadastro do profissional; sem especialidades, mostra a classificação dele. */
    private Map<String,String> especialidades(List<ProfessorProjecao> projecoes) {
        if(projecoes.isEmpty()) return Map.of();
        var nomes=new LinkedHashMap<String,List<String>>();var classificacoes=new HashMap<String,String>();
        for(var linha:jpa.especialidadesDosPerfis(projecoes.stream().map(p->Long.valueOf(p.identificador())).toList())) {
            var perfil=linha[0].toString();
            var lista=nomes.computeIfAbsent(perfil,k->new ArrayList<>());
            if(linha[1]!=null) lista.add(linha[1].toString());
            classificacoes.put(perfil,classificacao(Boolean.TRUE.equals(linha[2]),Boolean.TRUE.equals(linha[3])));
        }
        var resultado=new HashMap<String,String>();
        nomes.forEach((perfil,lista)->resultado.put(perfil,lista.isEmpty()?classificacoes.get(perfil):String.join(", ",lista)));
        return resultado;
    }
    private static String classificacao(boolean professor,boolean personal) {
        return professor&&personal?"Professor e personal trainer":personal?"Personal trainer":"Professor";
    }
    private static ProfessorProjecao comEspecialidade(ProfessorProjecao p,Map<String,String> especialidades) {
        var especialidade=especialidades.get(p.identificador());
        return especialidade==null?p:new ProfessorProjecao(p.identificador(),p.nome(),especialidade,p.biografia(),p.demonstracao(),p.estatisticas());
    }
}
