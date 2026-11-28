import { Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { mensagemDeErro } from '../formatacao';
import {
  DetalhePlano,
  DiaSemana,
  FaixaObjetivo,
  FormularioPlano,
  Objetivo,
  PlanoAgregado,
  PlanoEnvio,
  ROTULOS_DIA,
  ROTULOS_OBJETIVO,
  DivisaoTreinoEnvio,
  TreinosService,
} from './treinos.service';

interface DivisaoTreinoEdicao extends DivisaoTreinoEnvio {
  exercicioEscolhido: string;
}

const INTERVALO_PADRAO = 60;

@Component({
  selector: 'app-plano-formulario',
  imports: [FormsModule, RouterLink],
  templateUrl: './plano-formulario.component.html',
  styleUrl: '../telas.scss',
})
export class PlanoFormularioComponent {
  private readonly rota = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly api = inject(TreinosService);
  private readonly destroy = inject(DestroyRef);
  readonly rotulosDia = ROTULOS_DIA;
  readonly rotulosObjetivo = ROTULOS_OBJETIVO;
  readonly formulario = signal<FormularioPlano>(this.rota.snapshot.data['tela'].formulario);
  readonly plano = signal<PlanoAgregado | null>(this.rota.snapshot.data['tela'].plano);
  readonly divisoes = signal<DivisaoTreinoEdicao[]>([]);
  readonly ocupado = signal(false);
  readonly erro = signal('');
  /** Motivo da RN003 exibido em cada divisão, indexado pelo dia. */
  readonly repeticoes = signal<Record<string, string>>({});
  readonly alteracao = computed(() => this.plano() !== null);
  alunoEscolhido = '';
  nome = '';
  frequencia = 1;

  constructor() {
    const plano = this.plano();
    if (plano) {
      this.alunoEscolhido = plano.aluno;
      this.nome = plano.nome;
      this.frequencia = plano.frequenciaSemanal;
      this.divisoes.set(plano.divisoes.map((divisao) => ({ ...divisao, exercicioEscolhido: '' })));
    } else {
      this.alunoEscolhido = this.rota.snapshot.queryParamMap.get('aluno') ?? '';
    }
    this.rota.data.pipe(takeUntilDestroyed()).subscribe(() => this.erro.set(''));
  }

  diaSelecionado(dia: DiaSemana) {
    return this.divisoes().some((divisao) => divisao.dia === dia);
  }

  alternarDia(dia: DiaSemana) {
    if (this.diaSelecionado(dia)) {
      this.divisoes.set(this.divisoes().filter((divisao) => divisao.dia !== dia));
      return;
    }
    const novo: DivisaoTreinoEdicao = {
      nome: `Divisão de ${ROTULOS_DIA[dia]}`,
      dia,
      objetivo: 'HIPERTROFIA',
      series: [],
      exercicioEscolhido: '',
    };
    const ordem = this.formulario().dias;
    this.divisoes.set(
      [...this.divisoes(), novo].sort((a, b) => ordem.indexOf(a.dia) - ordem.indexOf(b.dia)),
    );
  }

  faixa(objetivo: Objetivo): FaixaObjetivo {
    return this.formulario().objetivos.find((item) => item.objetivo === objetivo)!;
  }


  nomeExercicio(identificador: string) {
    return (
      this.formulario().exercicios.find((exercicio) => exercicio.identificador === identificador)
        ?.nome ?? identificador
    );
  }

  adicionarExercicio(divisao: DivisaoTreinoEdicao) {
    if (!divisao.exercicioEscolhido) return;
    // RN003: o mesmo exercício não pode se repetir na divisão
    const repetido = divisao.series.some((serie) => serie.exercicio === divisao.exercicioEscolhido);
    const motivo = repetido
      ? `O exercício ${this.nomeExercicio(divisao.exercicioEscolhido)} já faz parte do divisao ${divisao.nome}`
      : '';
    this.repeticoes.set({ ...this.repeticoes(), [divisao.dia]: motivo });
    if (repetido) return;
    const faixa = this.faixa(divisao.objetivo);
    divisao.series.push({
      exercicio: divisao.exercicioEscolhido,
      quantidade: faixa.seriesMinimas,
      repeticoesMinimas: faixa.repeticoesMinimas,
      repeticoesMaximas: faixa.repeticoesMaximas,
      carga: 0,
      intervaloSegundos: INTERVALO_PADRAO,
    });
    divisao.exercicioEscolhido = '';
    this.divisoes.set([...this.divisoes()]);
  }

  removerExercicio(divisao: DivisaoTreinoEdicao, exercicio: string) {
    divisao.series = divisao.series.filter((serie) => serie.exercicio !== exercicio);
    this.divisoes.set([...this.divisoes()]);
  }

  private montarEnvio(): PlanoEnvio {
    return {
      nome: this.nome,
      frequenciaSemanal: this.frequencia,
      divisoes: this.divisoes().map(({ exercicioEscolhido, ...divisao }) => divisao),
    };
  }

  salvar() {
    if (this.ocupado()) return;
    const plano = this.plano();
    if (!plano && !this.alunoEscolhido) {
      this.erro.set('Selecione o aluno do plano.');
      return;
    }
    const envio = this.montarEnvio();
    const requisicao = plano
      ? this.api.revisar(plano.identificador, envio)
      : this.api.criar(this.alunoEscolhido, envio);
    this.ocupado.set(true);
    this.erro.set('');
    requisicao
      .pipe(
        takeUntilDestroyed(this.destroy),
        finalize(() => this.ocupado.set(false)),
      )
      .subscribe({
        next: (detalhe) => this.abrir(detalhe),
        error: (falha) =>
          this.erro.set(mensagemDeErro(falha, 'Não foi possível salvar o plano. Tente novamente.')),
      });
  }

  encerrar() {
    const plano = this.plano();
    if (!plano || this.ocupado() || !window.confirm('Encerrar este plano de treino?')) return;
    this.ocupado.set(true);
    this.erro.set('');
    this.api
      .executarAcao(plano.identificador, 'encerrar')
      .pipe(
        takeUntilDestroyed(this.destroy),
        finalize(() => this.ocupado.set(false)),
      )
      .subscribe({
        next: (detalhe) => this.abrir(detalhe),
        error: (falha) =>
          this.erro.set(mensagemDeErro(falha, 'Não foi possível encerrar o plano.')),
      });
  }

  private abrir(detalhe: DetalhePlano) {
    this.router.navigate(['/core/plano-de-treino', detalhe.plano.identificador, 'visualizacao']);
  }
}
