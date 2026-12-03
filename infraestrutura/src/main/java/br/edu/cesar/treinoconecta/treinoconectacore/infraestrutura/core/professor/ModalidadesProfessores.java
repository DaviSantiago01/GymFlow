package br.edu.cesar.treinoconecta.treinoconectacore.infraestrutura.core.professor;

import java.util.*;

/** Modalidades (especialidades do cadastro da equipe) e classificação do profissional dono de cada perfil de professor. */
public final class ModalidadesProfessores {
    public record Perfil(List<String> modalidades,String classificacao) {
        /** Texto curto do perfil: as modalidades, ou a classificação quando não há nenhuma. */
        public String resumo() { return modalidades.isEmpty()?classificacao:String.join(", ",modalidades); }
    }
    private ModalidadesProfessores() { }
    /** Perfis sem profissional (exemplos antigos) não aparecem no mapa. */
    public static Map<String,Perfil> dos(IProfessorRepositorioJpa jpa,Collection<String> perfis) {
        if(perfis.isEmpty()) return Map.of();
        var nomes=new LinkedHashMap<String,List<String>>();var classificacoes=new HashMap<String,String>();
        for(var linha:jpa.especialidadesDosPerfis(perfis.stream().distinct().map(Long::valueOf).toList())) {
            var perfil=linha[0].toString();
            var lista=nomes.computeIfAbsent(perfil,k->new ArrayList<>());
            if(linha[1]!=null) lista.add(linha[1].toString());
            classificacoes.put(perfil,classificacao(Boolean.TRUE.equals(linha[2]),Boolean.TRUE.equals(linha[3])));
        }
        var resultado=new HashMap<String,Perfil>();
        nomes.forEach((perfil,lista)->resultado.put(perfil,new Perfil(List.copyOf(lista),Objects.requireNonNull(classificacoes.get(perfil)))));
        return resultado;
    }
    private static String classificacao(boolean professor,boolean personal) {
        return professor&&personal?"Professor e personal trainer":personal?"Personal trainer":"Professor";
    }
}
