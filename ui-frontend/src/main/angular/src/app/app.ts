import { AutorizacoesAluno } from './alunos/alunos.service';
import { Component, computed, inject, signal } from '@angular/core';
import {
  NavigationEnd,
  NavigationError,
  Router,
  RouterLink,
  RouterLinkActive,
  RouterOutlet,
} from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NotificacoesComponent } from '../d5/bootstrap/notificacoes.component';
import { ServicoAutenticacao, ServicoNotificacao } from '../d5';
import { perfilDaSessao } from './perfil';
import { AutorizacoesExecucao } from './treinos/treinos.service';

const CHAVE_MENU_CURTO = 'gymflow.menuCurto';
const CHAVE_SECOES_RECOLHIDAS = 'gymflow.secoesRecolhidas';

function lerPreferencia(chave: string): string | null {
  try {
    return globalThis.localStorage?.getItem(chave) ?? null;
  } catch {
    return null;
  }
}

function salvarPreferencia(chave: string, valor: string) {
  try {
    if (valor) globalThis.localStorage?.setItem(chave, valor);
    else globalThis.localStorage?.removeItem(chave);
  } catch {
    // sem armazenamento local, a preferência vale só nesta visita
  }
}

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, NotificacoesComponent],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  protected readonly servicoAutenticacao = inject(ServicoAutenticacao);
  private readonly router = inject(Router);
  private readonly notificacoes = inject(ServicoNotificacao);
  protected readonly menuAberto = signal(false);
  /** Menu lateral só com ícones (telas largas); a escolha fica salva no navegador. */
  protected readonly menuCurto = signal(lerPreferencia(CHAVE_MENU_CURTO) === 'sim');
  private readonly secoesRecolhidas = signal<ReadonlySet<string>>(
    new Set(lerPreferencia(CHAVE_SECOES_RECOLHIDAS)?.split(',').filter(Boolean) ?? []),
  );
  protected readonly inicialUsuario = computed(() =>
    (this.servicoAutenticacao.usuarioAtual() ?? '').trim().charAt(0).toUpperCase(),
  );
  protected readonly perfilAtual = computed(() =>
    perfilDaSessao(this.servicoAutenticacao.autorizacoes()),
  );
  protected readonly podeRegistrarExecucao = computed(
    () =>
      this.servicoAutenticacao.autorizacoesDe<AutorizacoesExecucao>('execucaoDeExercicio')
        ?.registrar ?? false,
  );

  protected readonly podeGerenciarAlunos = computed(
    () => this.servicoAutenticacao.autorizacoesDe<AutorizacoesAluno>('aluno')?.gerenciar ?? false,
  );

  constructor() {
    this.router.events.pipe(takeUntilDestroyed()).subscribe((evento) => {
      if (evento instanceof NavigationEnd) this.menuAberto.set(false);
      if (evento instanceof NavigationError) {
        this.notificacoes.publicar(
          'erro',
          evento.error?.error?.mensagem ??
            'Não foi possível carregar a tela. Verifique sua conexão e tente novamente.',
          0,
        );
      }
    });
  }

  protected avaliacoesAtivas() {
    return /^\/core\/(professor|avaliacao-professor|treino)\//.test(this.router.url);
  }

  protected gruposAtivos() {
    return this.router.url.startsWith('/core/grupo-treino/');
  }

  protected armariosAtivos() {
    return /^\/core\/(armario|reserva-armario)\//.test(this.router.url);
  }

  protected relatoriosAtivos() {
    return /^\/core\/relatorio\/(?!painel)/.test(this.router.url);
  }

  protected recomendacoesAtivas() {
    return /^\/core\/recomendacao\/(minhas|historico|\d+\/(visualizacao|versoes))/.test(this.router.url);
  }

  protected perfilAtivo() {
    return this.router.url.startsWith('/core/perfil-aluno/');
  }

  protected alternarMenuCurto() {
    const curto = !this.menuCurto();
    this.menuCurto.set(curto);
    salvarPreferencia(CHAVE_MENU_CURTO, curto ? 'sim' : '');
  }

  protected secaoRecolhida(secao: string) {
    return !this.menuCurto() && this.secoesRecolhidas().has(secao);
  }

  protected alternarSecao(secao: string) {
    const recolhidas = new Set(this.secoesRecolhidas());
    if (!recolhidas.delete(secao)) recolhidas.add(secao);
    this.secoesRecolhidas.set(recolhidas);
    salvarPreferencia(CHAVE_SECOES_RECOLHIDAS, [...recolhidas].join(','));
  }

  protected sair() {
    this.menuAberto.set(false);
    this.servicoAutenticacao.sair().subscribe(() => this.router.navigateByUrl('/login'));
  }
}
