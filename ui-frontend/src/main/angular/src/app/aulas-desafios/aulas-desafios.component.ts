import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Aula, Avaliacao, Desafio, AulasDesafiosService, GradeDia, HorarioGrade, Professor, hojeNaAcademia, podeAgendar } from './aulas-desafios.service';
import { GruposService, TreinoResumo, situacaoAgendamento } from '../grupos/grupos.service';

@Component({
  selector: 'app-aulas-desafios', standalone: true, imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './aulas-desafios.component.html', styleUrls: ['../telas.scss', './aulas-desafios.component.scss'],
})
export class AulasDesafiosComponent implements OnInit {
  private readonly api = inject(AulasDesafiosService);
  private readonly route = inject(ActivatedRoute);
  private readonly grupos = inject(GruposService);
  readonly modo = this.route.snapshot.data['modo'] as string;
  readonly id = Number(this.route.snapshot.paramMap.get('id'));
  readonly aulas = signal<Aula[]>([]);
  readonly aulaAtual = signal<Aula | null>(null);
  /** Grade do aluno: a data, depois o horário do dia e, por fim, a aula que ele confirma. */
  readonly hoje = hojeNaAcademia();
  dataGrade = this.hoje;
  readonly grade = signal<GradeDia | null>(null);
  readonly carregandoGrade = signal(false);
  readonly horarioEscolhido = signal<HorarioGrade | null>(null);
  readonly aulaEscolhida = signal<Aula | null>(null);
  readonly podeAgendar = podeAgendar;
  readonly desafios = signal<Desafio[]>([]);
  readonly professores = signal<Professor[]>([]);
  readonly alunos = signal<{ identificador: number; nome: string }[]>([]);
  readonly inscricoes = signal<Record<string, unknown>[]>([]);
  readonly notificacoes = signal<Record<string, unknown>[]>([]);
  readonly notificacoesErro = signal(false);
  readonly treinosGrupo = signal<TreinoResumo[]>([]);
  situacaoTreino(t: TreinoResumo) { return situacaoAgendamento(t, Date.now()); }
  readonly avaliacoes = signal<Avaliacao[]>([]);
  readonly evolucoes = signal<Record<string, unknown>[]>([]);
  readonly erro = signal('');
  readonly sucesso = signal('');
  readonly carregando = signal(false);
  filtroData = '';
  busca = '';
  modalidade = '';
  editandoAula: number | null = null;
  editandoAvaliacao: number | null = null;
  aulaForm = { titulo: '', modalidade: '', descricao: '', data: '', inicio: '', fim: '', limite: 12, professor: 0 };
  desafioForm = { titulo: '', indicador: 'PESO', inicio: '', fim: '' };
  avaliacaoForm = { desafio: 0, aluno: 0, profissional: 0, tipo: 'INICIAL', peso: 0, cintura: 0, gordura: 0 };
  metasDesafio: Record<number, number | null> = {};

  ngOnInit() { this.carregar(); }

  carregar() {
    this.erro.set(''); this.sucesso.set('');
    if (this.modo === 'aulas-grade') this.carregarGrade();
    if (this.modo.startsWith('aulas-gestao')) {
      this.api.aulas(this.filtroData, this.modalidade, this.busca).subscribe({ next: x => this.aulas.set(x), error: e => this.falha(e) });
      if (this.modo === 'aulas-gestao') {
        this.notificacoesErro.set(false);
        this.api.notificacoes().subscribe({ next: x => { this.notificacoes.set(x); this.notificacoesErro.set(false); }, error: e => { this.notificacoes.set([]); this.notificacoesErro.set(true); this.falha(e); } });
      }
      if (this.modo === 'aulas-gestao') this.api.professores().subscribe({ next: x => this.professores.set(x), error: e => this.falha(e) });
    }
    if (this.modo === 'aulas-minhas') {
      this.api.minhasAulas().subscribe({ next: x => this.inscricoes.set(x), error: e => this.falha(e) });
      this.grupos.agendamentos().subscribe({ next: x => this.treinosGrupo.set(x), error: () => this.treinosGrupo.set([]) });
    }
    if (this.modo === 'aulas-inscritos') {
      this.api.aula(this.id).subscribe({ next: x => this.aulaAtual.set(x), error: e => this.falha(e) });
      this.api.inscritos(this.id).subscribe({ next: x => this.inscricoes.set(x), error: e => this.falha(e) });
      this.notificacoesErro.set(false);
      this.api.notificacoes().subscribe({ next: x => { this.notificacoes.set(x); this.notificacoesErro.set(false); }, error: e => { this.notificacoes.set([]); this.notificacoesErro.set(true); this.falha(e); } });
    }
    if (this.modo.startsWith('desafio')) {
      this.api.desafios().subscribe({ next: x => this.desafios.set(x), error: e => this.falha(e) });
      if (this.modo === 'desafio-avaliacoes') {
        this.api.professores().subscribe({ next: x => this.professores.set(x), error: e => this.falha(e) });
        this.api.alunos().subscribe({ next: x => this.alunos.set(x), error: e => this.falha(e) });
        if (this.id) this.carregarAvaliacoes(this.id);
      }
      if (this.modo === 'desafio-evolucao') this.api.evolucao(this.id).subscribe({ next: x => this.evolucoes.set(x), error: e => this.falha(e) });
    }
  }

  /** Carrega a grade completa da data; o horário escolhido continua escolhido, com as aulas atualizadas. */
  carregarGrade() {
    const data = this.dataGrade;
    if (!data) { this.grade.set(null); this.horarioEscolhido.set(null); this.aulaEscolhida.set(null); return; }
    this.carregandoGrade.set(true);
    this.api.grade(data).subscribe({
      next: g => {
        if (data !== this.dataGrade) return; // resposta atrasada de uma data que o aluno já trocou
        this.carregandoGrade.set(false); this.grade.set(g);
        const atual = this.horarioEscolhido();
        const horario = atual ? this.horariosVisiveis().find(h => h.inicio === atual.inicio && !h.encerrado) ?? null : null;
        this.horarioEscolhido.set(horario);
        const aula = this.aulaEscolhida();
        this.aulaEscolhida.set(horario?.aulas.find(a => a.identificador === aula?.identificador && podeAgendar(a)) ?? null);
      },
      error: e => { this.carregandoGrade.set(false); this.grade.set(null); this.falha(e); },
    });
  }
  private normalizarModalidade(modalidade: string) {
    return modalidade.trim().replace(/\s+/g, ' ').normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLocaleLowerCase('pt-BR');
  }
  modalidadesGrade() {
    const modalidades = new Map<string, string>();
    for (const horario of this.grade()?.horarios ?? []) {
      for (const aula of horario.aulas) {
        const exibicao = aula.modalidade.trim().replace(/\s+/g, ' ');
        const chave = this.normalizarModalidade(exibicao);
        if (chave && !modalidades.has(chave)) modalidades.set(chave, exibicao);
      }
    }
    const selecionada = this.filtroModalidadeGrade.trim().replace(/\s+/g, ' ');
    const chaveSelecionada = this.normalizarModalidade(selecionada);
    if (chaveSelecionada && !modalidades.has(chaveSelecionada)) modalidades.set(chaveSelecionada, selecionada);
    return [...modalidades.values()].sort((a, b) => a.localeCompare(b, 'pt-BR'));
  }
  filtroModalidadeGrade = '';
  aulasDoHorario(h: HorarioGrade) {
    const filtro = this.normalizarModalidade(this.filtroModalidadeGrade);
    return filtro ? h.aulas.filter(a => this.normalizarModalidade(a.modalidade) === filtro) : h.aulas;
  }
  horariosVisiveis() {
    const horarios = this.grade()?.horarios ?? [];
    return this.normalizarModalidade(this.filtroModalidadeGrade)
      ? horarios.filter(h => this.aulasDoHorario(h).length > 0)
      : horarios;
  }
  escolherModalidadeGrade(modalidade: string) {
    this.filtroModalidadeGrade = modalidade;
    const horarioAtual = this.horarioEscolhido();
    if (horarioAtual && !this.aulasDoHorario(horarioAtual).length) {
      this.horarioEscolhido.set(null);
      this.aulaEscolhida.set(null);
    } else {
      const aula = this.aulaEscolhida();
      if (aula && (!horarioAtual || !this.aulasDoHorario(horarioAtual).some(x => x.identificador === aula.identificador))) this.aulaEscolhida.set(null);
    }
  }
  cancelarInscricaoGrade(a: Aula) {
    if (this.carregando() || a.inscricao == null) return;
    if (this.cancelamentoForaDoPrazo(a.data, a.inicio)) {
      this.sucesso.set('');
      this.erro.set('O cancelamento so e permitido ate 30 minutos antes do inicio da aula.');
      return;
    }
    this.executar(this.api.cancelarInscricao(a.inscricao), () => {
      this.aulaEscolhida.set(null);
      this.sucesso.set('Inscricao cancelada; a vaga foi liberada.');
      this.carregarGrade();
    });
  }
  escolherData(data: string) {
    this.dataGrade = data; this.horarioEscolhido.set(null); this.aulaEscolhida.set(null); this.erro.set(''); this.sucesso.set(''); this.carregarGrade();
  }
  escolherHorario(h: HorarioGrade) {
    if (h.encerrado) return;
    this.horarioEscolhido.set(h); this.aulaEscolhida.set(null); this.erro.set(''); this.sucesso.set('');
  }
  escolherAula(a: Aula) { if (podeAgendar(a)) this.aulaEscolhida.set(a); }
  confirmarAula() {
    const a = this.aulaEscolhida();
    if (!a || this.carregando()) return;
    this.executar(this.api.inscrever(a.identificador), () => {
      this.aulaEscolhida.set(null); this.recarregar();
      this.sucesso.set(`Aula agendada: ${a.modalidade} com ${a.professorNome}, às ${a.inicio.slice(0, 5)}. Ela está em Meus agendamentos.`);
    });
  }
  /** Resumo da faixa na grade: quantas aulas há e se ainda dá para agendar. */
  resumoHorario(h: HorarioGrade) {
    if (h.encerrado) return 'Encerrado';
    const aulasVisiveis = this.aulasDoHorario(h);
    if (!aulasVisiveis.length) return this.filtroModalidadeGrade ? 'Sem aula desta modalidade' : 'Sem aula';
    const livres = aulasVisiveis.filter(podeAgendar).length;
    return `${aulasVisiveis.length} aula${aulasVisiveis.length > 1 ? 's' : ''}${livres ? '' : ' · sem vaga'}`;
  }
  quantidadeCancelamentos() {
    return this.inscricoes().filter(i => ['CANCELADO', 'CANCELADO_PELA_ACADEMIA'].includes(String(i['status']))).length;
  }
  private inicioAulaEmMillis(data: string, inicio: string) {
    return Date.parse(`${data}T${inicio.slice(0, 8)}-03:00`);
  }
  cancelamentoForaDoPrazo(data: string, inicio: string) {
    const inicioMillis = this.inicioAulaEmMillis(data, inicio);
    return !Number.isFinite(inicioMillis) || inicioMillis - Date.now() < 30 * 60 * 1000;
  }
  cancelamentoForaDoPrazoInscricao(i: Record<string, unknown>) {
    return this.cancelamentoForaDoPrazo(String(i['data'] ?? ''), String(i['inicio'] ?? ''));
  }
  cancelarInscricao(id: number, data: string, inicio: string) {
    if (this.carregando()) return;
    if (this.cancelamentoForaDoPrazo(data, inicio)) {
      this.sucesso.set('');
      this.erro.set('O cancelamento só pode ser feito até 30 minutos antes do início da aula.');
      return;
    }
    this.executar(this.api.cancelarInscricao(id), () => { this.recarregar(); this.sucesso.set('Inscrição cancelada; a vaga foi liberada.'); });
  }
  private somarDias(data: string, dias: number) {
    const [ano, mes, dia] = data.split('-').map(Number);
    return new Date(Date.UTC(ano, mes - 1, dia + dias)).toISOString().slice(0, 10);
  }
  prazoInscricaoAberto(d: Desafio) {
    const hoje = hojeNaAcademia();
    return d.status === 'ABERTO' && hoje <= d.fim && hoje <= this.somarDias(d.inicio, 5);
  }
  metaDesafioValida(d: Desafio) {
    const meta = this.metasDesafio[d.identificador];
    return meta !== null && meta !== undefined && Number.isFinite(meta) && meta > 0;
  }
  estadoInscricaoDesafio(d: Desafio) {
    if (d.status === 'ENCERRADO') return 'Desafio encerrado.';
    if (!this.prazoInscricaoAberto(d)) return 'Prazo de inscrição encerrado.';
    return `Inscrição aberta para sua conta até ${this.somarDias(d.inicio, 5)}; exige avaliação inicial registrada pela equipe.`;
  }
  salvarAula() {
    this.executar(this.api.salvarAula(this.aulaForm, this.editandoAula ?? undefined), () => {
      this.sucesso.set(this.editandoAula ? 'Aula atualizada.' : 'Aula cadastrada.');
      this.editandoAula = null; this.aulaForm = { titulo: '', modalidade: '', descricao: '', data: '', inicio: '', fim: '', limite: 12, professor: 0 }; this.carregar();
    });
  }
  editar(a: Aula) {
    this.editandoAula = a.identificador;
    this.aulaForm = { titulo: a.titulo, modalidade: a.modalidade, descricao: a.descricao ?? '', data: a.data, inicio: a.inicio.slice(0,5), fim: a.fim.slice(0,5), limite: a.limite, professor: a.professor };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
  cancelarAula(a: Aula) { if (confirm(`Cancelar a turma “${a.titulo}” e notificar os inscritos?`)) this.executar(this.api.cancelarAula(a.identificador), () => { this.sucesso.set('Turma cancelada e inscritos notificados.'); this.carregar(); }); }
  /** Na grade, recarrega a data atual sem perder o horário escolhido. */
  private recarregar() { if (this.modo === 'aulas-grade') this.carregarGrade(); else this.carregar(); }
  cancelarInscricaoGestao(id: number) { if (this.carregando()) return; this.executar(this.api.cancelarInscricaoGestao(id), () => { this.sucesso.set('Inscrição cancelada e vaga liberada.'); this.carregar(); }); }
  criarDesafio() { this.executar(this.api.criarDesafio(this.desafioForm), () => { this.sucesso.set('Desafio criado.'); this.desafioForm = { titulo: '', indicador: 'PESO', inicio: '', fim: '' }; this.carregar(); }); }
  carregarAvaliacoes(id: number) { this.avaliacaoForm.desafio = id; this.api.avaliacoes(id).subscribe({ next: x => this.avaliacoes.set(x), error: e => this.falha(e) }); }
  salvarAvaliacao() {
    if (this.carregando()) return;
    const operacao = this.editandoAvaliacao ? this.api.editarAvaliacao(this.editandoAvaliacao, this.avaliacaoForm) : this.api.salvarAvaliacao(this.avaliacaoForm);
    const editando = this.editandoAvaliacao !== null;
    this.executar(operacao, () => { this.editandoAvaliacao = null; this.sucesso.set(editando ? 'Medidas da avaliação atualizadas.' : 'Avaliação registrada.'); this.carregarAvaliacoes(this.avaliacaoForm.desafio); });
  }
  editarAvaliacao(a: Avaliacao) { this.editandoAvaliacao = a.identificador; this.avaliacaoForm = { desafio: a.desafio, aluno: a.aluno, profissional: a.profissional, tipo: a.tipo, peso: a.peso, cintura: a.cintura, gordura: a.gordura }; }
  cancelarEdicaoAvaliacao() {
    const desafio = this.avaliacaoForm.desafio;
    this.editandoAvaliacao = null;
    this.avaliacaoForm = { desafio, aluno: 0, profissional: 0, tipo: 'INICIAL', peso: 0, cintura: 0, gordura: 0 };
  }
  excluirAvaliacao(a: Avaliacao) { if (confirm('Excluir esta avaliacao? Se for inicial e estiver vinculada a uma inscricao, a exclusao sera bloqueada.')) this.executar(this.api.excluirAvaliacao(a.identificador), () => { this.sucesso.set('Avaliacao removida.'); this.carregarAvaliacoes(a.desafio); }); }
  inscreverDesafio(d: Desafio) {
    if (this.carregando()) return;
    const meta = this.metasDesafio[d.identificador];
    if (!this.metaDesafioValida(d)) {
      this.erro.set('Informe uma meta numérica maior que zero.');
      this.sucesso.set('');
      return;
    }
    if (!this.prazoInscricaoAberto(d)) {
      this.erro.set(this.estadoInscricaoDesafio(d));
      this.sucesso.set('');
      return;
    }
    this.executar(this.api.inscreverDesafio({ desafio: d.identificador, indicador: d.indicador, meta }), () => this.sucesso.set('Inscrição no desafio confirmada para sua conta.'));
  }
  encerrar(d: Desafio) { this.executar(this.api.encerrarDesafio(d.identificador), () => { this.sucesso.set('Desafio consolidado e encerrado.'); this.carregar(); }); }
  percentagem(e: Record<string, unknown>) {
    const chave = String(e['indicador'] ?? '').toLowerCase() === 'peso' ? 'peso' : String(e['indicador'] ?? '').toLowerCase() === 'cintura' ? 'cintura' : 'gordura';
    const inicial = Number(e[chave + 'Inicial']); const atual = Number(e[chave + 'Atual']); const meta = Number(e['meta']);
    if (!inicial || !atual || !meta) return 0;
    return Math.min(100, Math.round((Math.abs(inicial - atual) / meta) * 100));
  }
  evolucoesOrdenadas() { return [...this.evolucoes()].sort((a, b) => this.percentagem(b) - this.percentagem(a)); }
  private executar<T>(op: import('rxjs').Observable<T>, ok: () => void) {
    if (this.carregando()) return;
    this.erro.set(''); this.sucesso.set(''); this.carregando.set(true);
    op.subscribe({ next: () => ok(), error: e => this.falha(e), complete: () => this.carregando.set(false) });
  }
  private falha(e: HttpErrorResponse) { this.carregando.set(false); this.erro.set(e.error?.mensagem ?? e.error?.message ?? e.error?.detail ?? e.message ?? 'Não foi possível concluir a operação.'); }
}
