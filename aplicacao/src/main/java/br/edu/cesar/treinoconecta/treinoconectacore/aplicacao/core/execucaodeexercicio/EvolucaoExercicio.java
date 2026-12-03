package br.edu.cesar.treinoconecta.treinoconectacore.aplicacao.core.execucaodeexercicio;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.exercicio.ExercicioIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.execucaodeexercicio.SugestaoProgressao;

/** Evolução de um exercício. A carga máxima permite à tela destacar as cargas inválidas (RN009). */
public record EvolucaoExercicio(AlunoIdentificador aluno, Optional<ExercicioIdentificador> exercicio,
        List<ExercicioExecutado> exercicios, List<ExecucaoDeExercicioProjecao> execucoes, Optional<BigDecimal> maiorCarga,
        Optional<SugestaoProgressao> sugestao, Optional<BigDecimal> cargaMaxima) { }
