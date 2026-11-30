package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.Aula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.InscricaoAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.SituacaoAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.spi.IAulaRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;

/** Turmas e inscrições guardadas em listas, no lugar das tabelas de aulas e inscrições. */
public final class AulaRepositorioMemoria extends RepositorioMemoria<AulaIdentificador, Aula> implements IAulaRepositorio {
    private final List<Inscricao> inscricoes = new ArrayList<>();

    @Override
    protected Aula identificar(Aula a, long numero) {
        return new Aula(Optional.of(new AulaIdentificador(String.valueOf(numero))), a.titulo(), a.modalidade(), a.descricao(), a.data(),
                a.periodo(), a.limite(), a.professor(), a.situacao());
    }

    @Override
    public boolean existeChoque(ProfissionalIdentificador professor, LocalDate data, LocalTime inicio, LocalTime fim,
            Optional<AulaIdentificador> ignorada) {
        return registros.values().stream().anyMatch(a -> a.situacao() == SituacaoAula.ABERTA && a.professor().equals(professor)
                && a.data().equals(data) && !a.getIdentificador().equals(ignorada)
                && a.periodo().inicio().isBefore(fim) && a.periodo().fim().isAfter(inicio));
    }

    @Override
    public int contarInscritos(AulaIdentificador aula) {
        return (int) inscricoes.stream().filter(i -> i.ativa() && i.aula().equals(aula)).count();
    }

    @Override
    public boolean existeInscricaoAtiva(AulaIdentificador aula, AlunoIdentificador aluno) {
        return inscricoes.stream().anyMatch(i -> i.ativa() && i.aula().equals(aula) && i.aluno().equals(aluno));
    }

    @Override
    public void inscrever(AulaIdentificador aula, AlunoIdentificador aluno, OffsetDateTime instante) {
        inscricoes.add(new Inscricao(inscricoes.size() + 1L, aula, aluno, true));
    }

    @Override
    public Optional<InscricaoAula> inscricaoAtiva(Long inscricao) {
        return inscricoes.stream().filter(i -> i.ativa() && i.id() == inscricao).findFirst()
                .map(i -> new InscricaoAula(i.aula(), i.aluno()));
    }

    @Override
    public boolean cancelarInscricao(Long inscricao, AlunoIdentificador aluno, OffsetDateTime agora) {
        return encerrar(i -> i.id() == inscricao && i.aluno().equals(aluno));
    }

    @Override
    public boolean cancelarInscricaoGestao(Long inscricao, OffsetDateTime agora) {
        return encerrar(i -> i.id() == inscricao);
    }

    @Override
    public boolean cancelarInscricaoDoAluno(AulaIdentificador aula, AlunoIdentificador aluno, OffsetDateTime agora) {
        return encerrar(i -> i.aula().equals(aula) && i.aluno().equals(aluno));
    }

    @Override
    public void cancelarInscritos(AulaIdentificador aula, String titulo, OffsetDateTime instante) {
        encerrar(i -> i.aula().equals(aula));
    }

    public List<Inscricao> inscricoes(AulaIdentificador aula) {
        return inscricoes.stream().filter(i -> i.aula().equals(aula)).toList();
    }

    private boolean encerrar(Predicate<Inscricao> filtro) {
        boolean alterou = false;
        for (int k = 0; k < inscricoes.size(); k++) {
            var inscricao = inscricoes.get(k);
            if (inscricao.ativa() && filtro.test(inscricao)) {
                inscricoes.set(k, new Inscricao(inscricao.id(), inscricao.aula(), inscricao.aluno(), false));
                alterou = true;
            }
        }
        return alterou;
    }

    public record Inscricao(long id, AulaIdentificador aula, AlunoIdentificador aluno, boolean ativa) {
    }
}
