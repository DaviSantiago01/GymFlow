package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.treino;

import java.time.Clock;
import java.util.*;
import org.springframework.data.domain.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.treino.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.treino.spi.ITreinoAplicacaoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.TreinoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor.IProfessorRepositorioJpa;
import br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor.ModalidadesProfessores;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;
public final class TreinoAplicacaoRepositorio extends AgregadoAplicacaoRepositorioAbstrato<TreinoProjecao,TreinoOrdenacao,TreinoConsulta> implements ITreinoAplicacaoRepositorio {
    private final ITreinoRepositorioJpa jpa;private final IProfessorRepositorioJpa professores;private final ISegurancaServico seguranca;private final Clock relogio;
    public TreinoAplicacaoRepositorio(ITreinoRepositorioJpa jpa,IProfessorRepositorioJpa professores,ISegurancaServico seguranca,Clock relogio){this.jpa=Objects.requireNonNull(jpa);this.professores=Objects.requireNonNull(professores);this.seguranca=Objects.requireNonNull(seguranca);this.relogio=Objects.requireNonNull(relogio);}
    protected Page<TreinoProjecao> pesquisar(TreinoConsulta consulta,Pageable pagina){
        var resultado=jpa.historico(seguranca.getUsuario(),relogio.instant(),PageRequest.of(pagina.getPageNumber(),pagina.getPageSize()));
        var perfis=ModalidadesProfessores.dos(professores,resultado.getContent().stream().map(TreinoProjecao::professor).toList());
        return resultado.map(t->comModalidades(t,perfis));
    }
    protected String paraPropriedadeOrdenacao(TreinoOrdenacao ordenacao){return "identificador";}
    public TreinoProjecao detalhe(TreinoIdentificador id,String usuario){
        var treino=jpa.detalhe(Long.valueOf(id.toString()),usuario,relogio.instant()).orElseThrow(()->new NoSuchElementException("Treino concluído não encontrado para este aluno"));
        return comModalidades(treino,ModalidadesProfessores.dos(professores,List.of(treino.professor())));
    }
    private static TreinoProjecao comModalidades(TreinoProjecao t,Map<String,ModalidadesProfessores.Perfil> perfis){
        var perfil=perfis.get(t.professor());
        return perfil==null?t:t.comModalidades(perfil.modalidades());
    }
}
