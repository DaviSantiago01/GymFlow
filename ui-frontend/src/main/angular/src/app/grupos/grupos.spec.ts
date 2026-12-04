import { describe, it, expect } from 'vitest';
import {
  validarNome,
  prazoDeConfirmacao,
  validarAgenda,
  instanteBrasil,
  podeResponder,
  podeCancelarPresenca,
  situacaoHorario,
  horarioDisponivel,
  situacaoAula,
  HorarioOpcao,
  TreinoResumo,
} from './grupos.service';
const inicio = Date.parse('2026-11-06T16:00:00Z'),
  prazo = Date.parse('2026-11-06T14:00:00Z');
const t = {
  membro: true,
  cancelamento: null,
  inicio: new Date(inicio).toISOString(),
  prazo: new Date(prazo).toISOString(),
  meuConvite: { situacao: 'PENDENTE' },
} as TreinoResumo;
describe('Regras da interface de grupos', () => {
  it('normaliza espaços e valida o tamanho do nome', () => {
    expect(validarNome('   ')).not.toBe('');
    expect(validarNome('a'.repeat(61))).not.toBe('');
    expect(validarNome(' ' + 'a'.repeat(60) + ' ')).toBe('');
  });
  it('converte data de Brasília sem depender do fuso do navegador', () =>
    expect(instanteBrasil('2026-11-06', '13:00')).toBe('2026-11-06T16:00:00.000Z'));
  it('define o prazo de confirmação uma hora antes do início', () => {
    expect(prazoDeConfirmacao('2026-11-06T16:00:00.000Z')).toBe('2026-11-06T15:00:00.000Z');
    expect(prazoDeConfirmacao('')).toBe('');
  });
  it('exige que o treino comece daqui a mais de uma hora', () => {
    const inicio = Date.parse(t.inicio);
    expect(validarAgenda(t.inicio, inicio - 3_600_001)).toBe('');
    expect(validarAgenda(t.inicio, inicio - 3_600_000)).not.toBe('');
    expect(validarAgenda(t.inicio, inicio)).not.toBe('');
    expect(validarAgenda('', prazo)).not.toBe('');
  });
  it('encerra confirmação no instante do prazo', () => {
    expect(podeResponder(t, prazo - 1)).toBe(true);
    expect(podeResponder(t, prazo)).toBe(false);
  });
  it('bloqueia resposta de ex-membro ou em treino cancelado', () => {
    expect(podeResponder({ ...t, membro: false }, prazo - 1)).toBe(false);
    expect(podeResponder({ ...t, cancelamento: '2026-11-06T12:00:00Z' }, prazo - 1)).toBe(false);
  });
  it('permite cancelar exatamente uma hora antes e bloqueia depois', () => {
    const confirmado = { ...t, meuConvite: { ...t.meuConvite!, situacao: 'CONFIRMADO' } };
    expect(podeCancelarPresenca(confirmado, inicio - 3600000)).toBe(true);
    expect(podeCancelarPresenca(confirmado, inicio - 3599999)).toBe(false);
    expect(podeCancelarPresenca(t, inicio - 7200000)).toBe(false);
  });
  it('resume o horário da grade pelas aulas que ainda aceitam o grupo', () => {
    const aula = {
      aula: '1',
      titulo: 'Funcional 13h',
      modalidade: 'Funcional',
      professor: 'Carlos Lima',
      inicio: '2026-11-06T16:00:00Z',
      fim: '2026-11-06T16:50:00Z',
      vagas: 15,
      limite: 20,
      situacao: 'DISPONIVEL' as const,
    };
    const h: HorarioOpcao = {
      inicio: '2026-11-06T16:00:00Z',
      fim: '2026-11-06T17:00:00Z',
      aberto: true,
      vagas: 16,
      aulas: [aula, { ...aula, aula: '2', professor: 'Ana Ribeiro', vagas: 1, limite: 12 }],
    };
    expect(situacaoHorario(h)).toBe('16 vagas');
    expect(horarioDisponivel(h)).toBe(true);
    expect(situacaoHorario({ ...h, vagas: 1, aulas: h.aulas.slice(1) })).toBe('1 vaga');
    // Horário sem aula pode ser escolhido: a tela avisa que não há aula marcada nele.
    const vazio = { ...h, vagas: 0, aulas: [] };
    expect(situacaoHorario(vazio)).toBe('Sem aula');
    expect(horarioDisponivel(vazio)).toBe(true);
    const lotada = { ...aula, vagas: 0, situacao: 'LOTADA' as const };
    expect(situacaoHorario({ ...h, vagas: 0, aulas: [lotada] })).toBe('Lotado');
    expect(situacaoAula(lotada)).toBe('Lotada');
    // O organizador já está inscrito na única aula do horário.
    expect(situacaoHorario({ ...h, vagas: 0, aulas: [{ ...aula, situacao: 'INSCRITO' }] })).toBe('Indisponível');
    expect(situacaoHorario({ ...h, aberto: false })).toBe('Encerrado');
    expect(horarioDisponivel({ ...h, aberto: false })).toBe(false);
  });
});
