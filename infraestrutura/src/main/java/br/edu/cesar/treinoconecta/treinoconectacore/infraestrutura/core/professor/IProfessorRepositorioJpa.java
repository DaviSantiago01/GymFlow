package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor;

import java.util.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.professor.ProfessorProjecao;
/** O quadro lista só perfis de profissionais ativos do cadastro da equipe (F008); o nome vem sincronizado dele. */
public interface IProfessorRepositorioJpa extends JpaRepository<ProfessorJpa,Long> {
    String PROJECAO="select new br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.professor.ProfessorProjecao(p.identificador,p.nome,p.especialidade,p.biografia,p.demonstracao,count(a.identificador),coalesce(sum(a.auxilio),0L),coalesce(sum(a.pontualidade),0L),coalesce(sum(a.postura),0L),coalesce(sum(a.didatica),0L),coalesce(sum(a.adequacao),0L)) ";
    String DO_CADASTRO=" join ProfissionalJpa f on f.identificador=p.profissional ";
    String FILTRO=" where f.situacao=br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.SituacaoProfissional.ATIVO and (:busca is null or lower(p.nome) like :busca escape '\\' or exists (select 1 from ProfissionalJpa g join g.especialidades e where g=f and lower(e.nome) like :busca escape '\\'))";
    String AGRUPAMENTO=" group by p.identificador,p.nome,p.especialidade,p.biografia,p.demonstracao";
    @Query(value=PROJECAO+"from ProfessorJpa p"+DO_CADASTRO+"left join AvaliacaoProfessorJpa a on a.professor=p"+FILTRO+AGRUPAMENTO,
            countQuery="select count(p) from ProfessorJpa p"+DO_CADASTRO+FILTRO)
    Page<ProfessorProjecao> pesquisar(@Nullable String busca,Pageable pagina);
    @Query(PROJECAO+"from ProfessorJpa p left join AvaliacaoProfessorJpa a on a.professor=p where p.identificador=:id"+AGRUPAMENTO)
    Optional<ProfessorProjecao> detalhe(Long id);
    Optional<ProfessorJpa> findByProfissional(Long profissional);
    /** Linhas PRO_ID, PES_NOME (nulo sem especialidade), PRF_PROFESSOR, PRF_PERSONAL_TRAINER do profissional dono de cada perfil. */
    @Query(value="select p.PRO_ID,e.PES_NOME,f.PRF_PROFESSOR,f.PRF_PERSONAL_TRAINER from PRO_PROFESSOR p join PRF_PROFISSIONAL f on f.PRF_ID=p.PRF_ID left join PES_PROFISSIONAL_ESPECIALIDADE e on e.PRF_ID=f.PRF_ID where p.PRO_ID in (:perfis) order by p.PRO_ID,e.PES_NOME",nativeQuery=true)
    List<Object[]> especialidadesDosPerfis(Collection<Long> perfis);
}
