package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.ConviteGrupo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.ConviteTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.GrupoTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.GrupoTreinoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.ParticipacaoGrupo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.SituacaoConviteTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.TreinoGrupo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.spi.IGrupoTreinoRepositorio;

public final class GrupoTreinoRepositorioMemoria extends RepositorioMemoria<GrupoTreinoIdentificador, GrupoTreino>
        implements IGrupoTreinoRepositorio {
    private long internos;

    @Override
    protected GrupoTreino identificar(GrupoTreino g, long numero) {
        return copiar(g, Optional.of(new GrupoTreinoIdentificador(String.valueOf(numero))));
    }

    /** Participações, convites e treinos novos recebem número, como aconteceria nas tabelas filhas. */
    @Override
    protected GrupoTreino preparar(GrupoTreino g) {
        return copiar(g, g.getIdentificador());
    }

    /**
     * Devolve uma cópia, como uma nova leitura do banco: se a operação falhar antes de {@link #alterar}, como na
     * transação desfeita, o grupo guardado não muda.
     */
    @Override
    public GrupoTreino bloquear(GrupoTreinoIdentificador id) {
        return copiar(buscarPorIdentificador(id), Optional.of(id));
    }

    private GrupoTreino copiar(GrupoTreino g, Optional<GrupoTreinoIdentificador> id) {
        var participacoes = g.getParticipacoes().stream()
                .map(p -> new ParticipacaoGrupo(numero(p.identificador()), p.aluno(), p.entrada(), p.saida())).toList();
        var convites = g.getConvites().stream()
                .map(c -> new ConviteGrupo(numero(c.identificador()), c.aluno(), c.situacao(), c.envio(), c.resposta())).toList();
        var treinos = g.getTreinos().stream().map(t -> new TreinoGrupo(numero(t.identificador()), t.inicio(), t.prazo(), t.criacao(),
                t.cancelamento(), t.convites().stream().map(c -> new ConviteTreino(numero(c.identificador()), c.aluno(), c.situacao(),
                        c.criacao(), c.resposta(), c.cancelamento(), c.motivo())).toList(), t.professor(), t.modalidade(), t.aula())).toList();
        return new GrupoTreino(id, g.getNome(), g.getOrganizador(), g.getAcademia(), g.getCriacao(), g.getEncerramento(),
                participacoes, convites, treinos);
    }

    private Optional<Long> numero(Optional<Long> atual) {
        return atual.isPresent() ? atual : Optional.of(++internos);
    }

    @Override
    public List<GrupoTreinoIdentificador> comTreinoNaAula(AulaIdentificador aula) {
        return registros.values().stream()
                .filter(g -> g.getTreinos().stream().anyMatch(t -> !t.cancelado() && t.aula().equals(Optional.of(aula))))
                .map(g -> g.getIdentificador().orElseThrow()).toList();
    }

    @Override
    public List<GrupoTreinoIdentificador> vencidos(Instant agora, int limite) {
        return registros.values().stream()
                .filter(g -> g.getTreinos().stream().anyMatch(t -> !t.prazo().isAfter(agora)
                        && t.convites().stream().anyMatch(c -> c.situacao() == SituacaoConviteTreino.PENDENTE)))
                .map(g -> g.getIdentificador().orElseThrow()).limit(limite).toList();
    }
}
