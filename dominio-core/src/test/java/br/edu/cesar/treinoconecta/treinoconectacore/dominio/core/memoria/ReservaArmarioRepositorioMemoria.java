package br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.memoria;

import java.time.Instant;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.ReservaArmario;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.ReservaArmarioIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.SituacaoReserva;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.spi.IReservaArmarioRepositorio;

public final class ReservaArmarioRepositorioMemoria extends RepositorioMemoria<ReservaArmarioIdentificador, ReservaArmario>
        implements IReservaArmarioRepositorio {
    @Override
    protected ReservaArmario identificar(ReservaArmario r, long numero) {
        return new ReservaArmario(Optional.of(new ReservaArmarioIdentificador(String.valueOf(numero))), r.getAluno(), r.getArmario(),
                r.getConfirmacao(), r.getInicio(), r.getTermino(), r.getEncerramento(), r.getSituacao());
    }

    @Override
    public boolean existeAtivaPorAluno(AlunoIdentificador aluno, Instant agora) {
        return registros.values().stream().anyMatch(r -> r.getAluno().equals(aluno) && r.ativaEm(agora));
    }

    @Override
    public boolean existeSobreposicao(ArmarioCodigo armario, Instant inicio, Instant termino) {
        return registros.values().stream().anyMatch(r -> r.getArmario().equals(armario) && r.getSituacao() == SituacaoReserva.ATIVA
                && r.getInicio().isBefore(termino) && r.getTermino().isAfter(inicio));
    }

    @Override
    public void vencerRelacionadas(AlunoIdentificador aluno, ArmarioCodigo armario, Instant agora) {
        registros.replaceAll((id, r) -> r.getAluno().equals(aluno) || r.getArmario().equals(armario) ? r.vencer(agora) : r);
    }

    @Override
    public int vencerTodas(Instant agora) {
        int vencidas = 0;
        for (var entrada : registros.entrySet()) {
            var depois = entrada.getValue().vencer(agora);
            if (depois != entrada.getValue()) vencidas++;
            entrada.setValue(depois);
        }
        return vencidas;
    }
}
