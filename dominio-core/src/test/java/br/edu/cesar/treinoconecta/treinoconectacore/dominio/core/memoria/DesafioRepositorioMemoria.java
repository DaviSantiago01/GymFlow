package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.AvaliacaoDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.Desafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.DesafioIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.IndicadorDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.TipoAvaliacaoDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.spi.IDesafioRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;

public final class DesafioRepositorioMemoria extends RepositorioMemoria<DesafioIdentificador, Desafio> implements IDesafioRepositorio {
    private final List<AvaliacaoDesafio> avaliacoes = new ArrayList<>();
    private final List<Inscricao> inscricoes = new ArrayList<>();

    public record Inscricao(DesafioIdentificador desafio, AlunoIdentificador aluno, IndicadorDesafio indicador, BigDecimal meta,
            Long avaliacaoInicial) {
    }

    @Override
    protected Desafio identificar(Desafio d, long numero) {
        return new Desafio(Optional.of(new DesafioIdentificador(String.valueOf(numero))), d.titulo(), d.indicador(), d.vigencia(),
                d.situacao());
    }

    @Override
    public boolean existeAvaliacaoInicial(DesafioIdentificador desafio, AlunoIdentificador aluno) {
        return buscarAvaliacaoInicial(desafio, aluno).isPresent();
    }

    @Override
    public Optional<AvaliacaoDesafio> buscarAvaliacaoInicial(DesafioIdentificador desafio, AlunoIdentificador aluno) {
        return avaliacoes.stream().filter(a -> a.desafio().equals(desafio) && a.aluno().equals(aluno)
                && a.tipo() == TipoAvaliacaoDesafio.INICIAL).findFirst();
    }

    @Override
    public boolean existeInscricao(DesafioIdentificador desafio, AlunoIdentificador aluno) {
        return inscricoes.stream().anyMatch(i -> i.desafio().equals(desafio) && i.aluno().equals(aluno));
    }

    @Override
    public void inscrever(Desafio desafio, AlunoIdentificador aluno, IndicadorDesafio indicador, BigDecimal meta, Long avaliacaoInicial,
            OffsetDateTime instante) {
        inscricoes.add(new Inscricao(desafio.identificador().orElseThrow(), aluno, indicador, meta, avaliacaoInicial));
    }

    @Override
    public AvaliacaoDesafio registrarAvaliacao(DesafioIdentificador desafio, AlunoIdentificador aluno,
            ProfissionalIdentificador profissional, TipoAvaliacaoDesafio tipo, BigDecimal peso, BigDecimal cintura, BigDecimal gordura,
            OffsetDateTime instante) {
        var avaliacao = new AvaliacaoDesafio(Optional.of(avaliacoes.size() + 1L), desafio, aluno, profissional, tipo, peso, cintura,
                gordura, instante);
        avaliacoes.add(avaliacao);
        return avaliacao;
    }

    @Override
    public Optional<AvaliacaoDesafio> buscarAvaliacao(Long identificador) {
        return avaliacoes.stream().filter(a -> a.identificador().equals(Optional.of(identificador))).findFirst();
    }

    @Override
    public boolean avaliacaoInicialEmUso(Long identificador) {
        return inscricoes.stream().anyMatch(i -> i.avaliacaoInicial().equals(identificador));
    }

    @Override
    public void alterarAvaliacao(AvaliacaoDesafio avaliacao) {
        avaliacoes.replaceAll(a -> a.identificador().equals(avaliacao.identificador()) ? avaliacao : a);
    }

    @Override
    public boolean excluirAvaliacao(Long identificador) {
        return avaliacoes.removeIf(a -> a.identificador().equals(Optional.of(identificador)));
    }

    @Override
    public void encerrar(Desafio desafio) {
        alterar(desafio);
    }

    public List<Inscricao> inscricoes(DesafioIdentificador desafio) {
        return inscricoes.stream().filter(i -> i.desafio().equals(desafio)).toList();
    }
}
