package br.edu.cesar.treinoconecta.treinoconectacore.ui.backend.seguranca;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Autorizacao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ParametrosAcademia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.AdesaoPlano;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.AdesaoPlanoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.adesaoplano.spi.IAdesaoPlanoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.AlunoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.DadosAluno;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.Email;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aluno.ResponsavelLegal;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.Armario;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.ArmarioCodigo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.armario.spi.IArmarioRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.DadosAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.PeriodoAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica.AvaliacaoFisicaServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica.IndicadorFisico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaofisica.MedidaCorporal;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor.AvaliacaoProfessorServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.avaliacaoprofessor.NotasAvaliacao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.DadosDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.DesafioServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.IndicadorDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.TipoAvaliacaoDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.desafio.VigenciaDesafio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.AreaEquipamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.DadosEquipamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.EquipamentoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.SituacaoEquipamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.equipamento.TipoEquipamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.execucaodeexercicio.ExecucaoDeExercicio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.execucaodeexercicio.spi.IExecucaoDeExercicioRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.exercicio.ExercicioIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.GrupoTreinoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.NomeGrupo;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.grupotreino.spi.IGrupoTreinoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade.FormaPagamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade.MensalidadeIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.mensalidade.MensalidadeServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.meta.MetaServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.metaacademia.MetaAcademiaServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ordemmanutencao.DadosOrdem;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.ordemmanutencao.OrdemManutencaoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.perfilaluno.PerfilAlunoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.PlanoIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.PlanoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.plano.spi.IPlanoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.DiaSemana;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.DivisaoTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.ObjetivoTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.PlanoDeTreino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.PlanoDeTreinoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.planodetreino.Serie;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.problemaequipamento.DadosProblema;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.problemaequipamento.GravidadeProblema;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.problemaequipamento.ProblemaEquipamentoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.Professor;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.ProfessorIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.professor.spi.IProfessorRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ClassificacaoProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.Cpf;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Cref;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalIdentificador;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.recomendacao.RecomendacaoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.registroacesso.RegistroAcesso;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.registroacesso.spi.IRegistroAcessoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.registroequipamento.RegistroEquipamentoServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.registroequipamento.ResultadoInspecao;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.Agrupamento;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.FiltrosRelatorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.IndicadorAcademia;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.RelatorioServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.relatorio.TipoRelatorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.PeriodoReserva;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.ReservaArmario;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.ReservaArmarioServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.reserva.spi.IReservaArmarioRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.Treino;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.treino.spi.ITreinoRepositorio;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.vinculopersonal.VinculoPersonalAlunoServico;

/**
 * Movimento completo da academia para o perfil de desenvolvimento: alunos, equipe, planos, treinos, avaliações,
 * armários, grupos, equipamentos, aulas, desafios, metas e relatórios. Tudo passa pelos serviços de domínio, com o
 * usuário de cada papel autenticado, para que as regras de negócio sejam as mesmas da aplicação. Registros com datas
 * passadas, que os serviços só aceitam no instante atual, são criados pelas fábricas do domínio e gravados pelos
 * repositórios. A carga roda uma única vez por banco.
 */
@Component
@Profile("desenvolvimento & !producao")
public class CargaDemonstracao {
    static final String CENARIO = "gymflow-movimento";
    static final String SENHA_ALUNOS = "gymflow2026";
    private static final Logger LOG = LoggerFactory.getLogger(CargaDemonstracao.class);
    private static final String GESTOR = "gestor";
    private static final String[] PERSONAIS = { "professor", "p", "q", "thiago.nascimento", "patricia.gomes" };

    /** Nome, usuário, CPF sem dígitos verificadores, nascimento, bairro, objetivo, nível. */
    private static final String[][] ALUNOS = {
        { "Ana Beatriz Ferreira", "ana.ferreira", "284715930", "1996-04-12", "Boa Viagem", "EMAGRECIMENTO", "INICIANTE" },
        { "Bruno Henrique Santos", "bruno.santos", "507326148", "1991-09-03", "Casa Forte", "HIPERTROFIA", "INTERMEDIARIO" },
        { "Camila Rodrigues Alves", "camila.alves", "613094275", "1999-01-27", "Graças", "CONDICIONAMENTO", "INICIANTE" },
        { "Diego Martins Oliveira", "diego.oliveira", "735281904", "1988-11-15", "Espinheiro", "HIPERTROFIA", "AVANCADO" },
        { "Eduarda Lima Barbosa", "eduarda.barbosa", "149862307", "2001-06-08", "Madalena", "EMAGRECIMENTO", "INTERMEDIARIO" },
        { "Felipe Augusto Cardoso", "felipe.cardoso", "826403519", "1994-03-21", "Pina", "CONDICIONAMENTO", "INTERMEDIARIO" },
        { "Gabriela Nunes Pereira", "gabriela.pereira", "391570846", "1997-12-02", "Aflitos", "HIPERTROFIA", "INICIANTE" },
        { "Henrique Duarte Moura", "henrique.moura", "958132460", "1985-07-19", "Torre", "EMAGRECIMENTO", "AVANCADO" },
        { "Isabela Carvalho Rocha", "isabela.rocha", "470639182", "2003-02-14", "Derby", "CONDICIONAMENTO", "INICIANTE" },
        { "João Victor Mendes", "joao.mendes", "162948735", "1993-10-30", "Parnamirim", "HIPERTROFIA", "INTERMEDIARIO" },
        { "Larissa Teixeira Gomes", "larissa.gomes", "583720614", "1990-05-25", "Jaqueira", "EMAGRECIMENTO", "INTERMEDIARIO" },
        { "Mateus Albuquerque Pinto", "mateus.pinto", "247805163", "2010-08-09", "Rosarinho", "CONDICIONAMENTO", "INICIANTE" },
    };

    /** Nome, CPF sem dígitos verificadores, CREF, especialidade, personal trainer, turno. */
    private static final Object[][] PROFISSIONAIS = {
        { "Thiago Nascimento", "318540276", "021457-G/PE", "Musculação", true, "manha" },
        { "Patrícia Gomes", "609283415", "034981-G/PE", "Treinamento funcional", true, "noite" },
        { "Rodrigo Farias", "742196530", "045362-G/PE", "Hipertrofia", true, "manha" },
        { "Fernanda Lopes", "853017642", "052784-G/PE", "Emagrecimento", true, "noite" },
        { "Marcelo Vasconcelos", "126479358", "063215-G/PE", "Pilates", false, "manha" },
        { "Aline Cavalcanti", "237581469", "071648-G/PE", "Ciclismo indoor", false, "noite" },
        { "Gustavo Barros", "348692570", "082931-G/PE", "Corrida", false, "manha" },
        { "Renata Queiroz", "459703681", "094572-G/PE", "Alongamento", false, "noite" },
    };

    /** Biografias dos perfis do quadro de professores, que já existem para cada profissional cadastrado. */
    private static final String[][] PROFESSORES = {
        { "Thiago Nascimento", "Musculação e força", "Treina atletas amadores há 9 anos e cuida da técnica antes da carga." },
        { "Patrícia Gomes", "Funcional e HIIT", "Monta circuitos curtos para quem tem pouco tempo e quer condicionamento." },
        { "Rodrigo Farias", "Hipertrofia", "Especialista em periodização para ganho de massa muscular." },
        { "Fernanda Lopes", "Emagrecimento", "Acompanha alunos em programas de perda de peso com treino e hábitos." },
        { "Marcelo Vasconcelos", "Pilates de solo", "Trabalha postura, mobilidade e controle do core." },
        { "Aline Cavalcanti", "Ciclismo indoor", "Conduz as turmas de bike com treinos por zonas de esforço." },
        { "Gustavo Barros", "Corrida e resistência", "Prepara alunos para provas de 5 e 10 km." },
    };

    private static final String[] COMENTARIOS = {
        "Corrigiu minha postura no agachamento e explicou o porquê de cada ajuste.",
        "Chegou no horário e acompanhou todas as séries de perto.",
        "Treino puxado na medida certa para o meu nível.",
        "Explica bem, mas poderia variar mais os exercícios.",
        "Atencioso, perguntou sobre a dor no joelho antes de começar.",
        "Me ajudou a ajustar a carga do supino com segurança.",
        "Achei o treino leve demais para o que combinamos.",
    };

    private final JdbcTemplate banco;
    private final TransactionTemplate transacao;
    private final Clock relogio;
    private final AlunoServico alunos;
    private final ProfissionalServico profissionais;
    private final VinculoPersonalAlunoServico vinculos;
    private final PlanoServico planos;
    private final IPlanoRepositorio planosRepositorio;
    private final IAdesaoPlanoRepositorio adesoes;
    private final AdesaoPlanoServico adesaoServico;
    private final MensalidadeServico mensalidades;
    private final IRegistroAcessoRepositorio acessos;
    private final PlanoDeTreinoServico planosDeTreino;
    private final IExecucaoDeExercicioRepositorio execucoes;
    private final AvaliacaoFisicaServico avaliacoesFisicas;
    private final MetaServico metas;
    private final PerfilAlunoServico perfis;
    private final RecomendacaoServico recomendacoes;
    private final IArmarioRepositorio armarios;
    private final ReservaArmarioServico reservas;
    private final IReservaArmarioRepositorio reservasRepositorio;
    private final IProfessorRepositorio professores;
    private final ITreinoRepositorio treinos;
    private final AvaliacaoProfessorServico avaliacoesProfessor;
    private final GrupoTreinoServico grupos;
    private final IGrupoTreinoRepositorio gruposRepositorio;
    private final EquipamentoServico equipamentos;
    private final RegistroEquipamentoServico inspecoes;
    private final ProblemaEquipamentoServico problemas;
    private final OrdemManutencaoServico ordens;
    private final AulaServico aulas;
    private final DesafioServico desafios;
    private final MetaAcademiaServico metasAcademia;
    private final RelatorioServico relatorios;

    public CargaDemonstracao(JdbcTemplate banco, PlatformTransactionManager gerenciador, Clock relogio, AlunoServico alunos,
            ProfissionalServico profissionais, VinculoPersonalAlunoServico vinculos, PlanoServico planos,
            IPlanoRepositorio planosRepositorio, IAdesaoPlanoRepositorio adesoes, AdesaoPlanoServico adesaoServico,
            MensalidadeServico mensalidades, IRegistroAcessoRepositorio acessos, PlanoDeTreinoServico planosDeTreino,
            IExecucaoDeExercicioRepositorio execucoes, AvaliacaoFisicaServico avaliacoesFisicas, MetaServico metas,
            PerfilAlunoServico perfis, RecomendacaoServico recomendacoes, IArmarioRepositorio armarios,
            ReservaArmarioServico reservas, IReservaArmarioRepositorio reservasRepositorio, IProfessorRepositorio professores,
            ITreinoRepositorio treinos, AvaliacaoProfessorServico avaliacoesProfessor, GrupoTreinoServico grupos,
            IGrupoTreinoRepositorio gruposRepositorio, EquipamentoServico equipamentos, RegistroEquipamentoServico inspecoes,
            ProblemaEquipamentoServico problemas, OrdemManutencaoServico ordens, AulaServico aulas, DesafioServico desafios,
            MetaAcademiaServico metasAcademia, RelatorioServico relatorios) {
        this.banco = Objects.requireNonNull(banco);
        this.transacao = new TransactionTemplate(Objects.requireNonNull(gerenciador));
        this.relogio = Objects.requireNonNull(relogio);
        this.alunos = alunos;
        this.profissionais = profissionais;
        this.vinculos = vinculos;
        this.planos = planos;
        this.planosRepositorio = planosRepositorio;
        this.adesoes = adesoes;
        this.adesaoServico = adesaoServico;
        this.mensalidades = mensalidades;
        this.acessos = acessos;
        this.planosDeTreino = planosDeTreino;
        this.execucoes = execucoes;
        this.avaliacoesFisicas = avaliacoesFisicas;
        this.metas = metas;
        this.perfis = perfis;
        this.recomendacoes = recomendacoes;
        this.armarios = armarios;
        this.reservas = reservas;
        this.reservasRepositorio = reservasRepositorio;
        this.professores = professores;
        this.treinos = treinos;
        this.avaliacoesProfessor = avaliacoesProfessor;
        this.grupos = grupos;
        this.gruposRepositorio = gruposRepositorio;
        this.equipamentos = equipamentos;
        this.inspecoes = inspecoes;
        this.problemas = problemas;
        this.ordens = ordens;
        this.aulas = aulas;
        this.desafios = desafios;
        this.metasAcademia = metasAcademia;
        this.relatorios = relatorios;
    }

    public void carregar() {
        try {
            transacao.executeWithoutResult(estado -> {
                int aplicado = banco.update("""
                        INSERT INTO DEM_CENARIO (DEM_NOME)
                        SELECT ? WHERE NOT EXISTS (SELECT 1 FROM DEM_CENARIO WHERE DEM_NOME = ?)
                        """, CENARIO, CENARIO);
                if (aplicado == 0) return;
                cadastrarTudo();
            });
        } catch (RuntimeException e) {
            LOG.warn("A carga de demonstração não foi aplicada e será tentada na próxima inicialização", e);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void cadastrarTudo() {
        var hoje = LocalDate.now(relogio.withZone(ParametrosAcademia.FUSO));
        var novosAlunos = cadastrarAlunos(hoje);
        var equipe = cadastrarEquipe(novosAlunos);
        var planosComerciais = cadastrarPlanos();
        matricular(novosAlunos, planosComerciais, hoje);
        registrarFrequencia(novosAlunos, hoje);
        var planosAtivos = prescreverTreinos(novosAlunos);
        registrarExecucoes(planosAtivos, hoje);
        avaliarFisicamente(novosAlunos, hoje);
        definirPerfis(novosAlunos);
        cadastrarArmariosEReservas(novosAlunos, hoje);
        avaliarProfessores(novosAlunos, equipe, hoje);
        var turmas = agendarAulas(novosAlunos, equipe, hoje);
        organizarGrupos(novosAlunos, turmas);
        cadastrarEquipamentos(hoje);
        lancarDesafios(novosAlunos, equipe, hoje);
        definirMetasDaAcademia(hoje);
        gerarRelatorios(hoje);
        gerarRecomendacoes(novosAlunos);
        LOG.info("Carga de demonstração aplicada: {} alunos, {} profissionais", novosAlunos.size(), equipe.size());
    }

    private List<AlunoIdentificador> cadastrarAlunos(LocalDate hoje) {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        var cadastrados = new ArrayList<AlunoIdentificador>();
        for (int i = 0; i < ALUNOS.length; i++) {
            var a = ALUNOS[i];
            var nascimento = LocalDate.parse(a[3]);
            Optional<ResponsavelLegal> responsavel = nascimento.plusYears(DadosAluno.MAIORIDADE).isAfter(hoje)
                    ? Optional.of(new ResponsavelLegal("Renata Albuquerque Pinto", new Cpf(cpf("358206417")), "(81) 99654-2087"))
                    : Optional.empty();
            var dados = new DadosAluno(a[0], new Cpf(cpf(a[2])), nascimento, Optional.of(new Email(a[1] + "@email.com.br")),
                    "(81) 9%04d-%04d".formatted(8100 + i * 37, 2300 + i * 113), "Rua do Futuro, " + (120 + i * 15) + ", " + a[4]
                            + ", Recife - PE", responsavel);
            cadastrados.add(alunos.cadastrarPelaAdministracao(dados, a[1], SENHA_ALUNOS).getIdentificador().orElseThrow());
        }
        return cadastrados;
    }

    private List<ProfissionalIdentificador> cadastrarEquipe(List<AlunoIdentificador> novosAlunos) {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        var equipe = new ArrayList<ProfissionalIdentificador>();
        for (var p : PROFISSIONAIS) {
            var classificacoes = (Boolean) p[4]
                    ? EnumSet.of(ClassificacaoProfissional.PROFESSOR, ClassificacaoProfissional.PERSONAL_TRAINER)
                    : EnumSet.of(ClassificacaoProfissional.PROFESSOR);
            var nome = (String) p[0];
            var contato = nome.toLowerCase().replace(' ', '.').replace('í', 'i').replace('á', 'a') + "@gymflow.com.br";
            var id = profissionais.cadastrar(nome, new Cpf(cpf((String) p[1])), new Cref((String) p[2]), contato, classificacoes)
                    .getIdentificador().orElseThrow();
            var especialidades = new ArrayList<Especialidade>(List.of(new Especialidade((String) p[3])));
            for (var modalidade : GradeDemonstracao.MODALIDADES.getOrDefault(nome, List.of()))
                if (!especialidades.contains(new Especialidade(modalidade))) especialidades.add(new Especialidade(modalidade));
            for (var especialidade : especialidades) profissionais.adicionarEspecialidade(id, especialidade);
            var manha = p[5].equals("manha");
            for (var dia : List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY,
                    DayOfWeek.FRIDAY)) {
                profissionais.adicionarDisponibilidade(id, dia, LocalTime.of(manha ? 6 : 14, 0), LocalTime.of(manha ? 13 : 21, 0));
            }
            equipe.add(id);
        }
        var personais = new ArrayList<ProfissionalIdentificador>(equipe.subList(0, 4));
        banco.queryForList("SELECT PRF_ID FROM PRF_PROFISSIONAL WHERE PRF_PERSONAL_TRAINER = TRUE AND PRF_SITUACAO = 'ATIVO'",
                Long.class).stream().map(id -> new ProfissionalIdentificador(Objects.requireNonNull(id).toString()))
                .filter(id -> !personais.contains(id)).findFirst().ifPresent(personais::add);
        for (int i = 0; i < novosAlunos.size() && i < personais.size() * 2; i++) {
            vinculos.vincular(personais.get(i % personais.size()), novosAlunos.get(i));
        }
        return equipe;
    }

    private Map<String, PlanoIdentificador> cadastrarPlanos() {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        Object[][] novos = { { "Semestral", "519.90", 6 }, { "Mensal Plus", "149.90", 1 }, { "Estudante", "79.90", 1 },
            { "Melhor Idade", "89.90", 1 }, { "Bimestral", "189.90", 2 }, { "Anual Família", "1799.90", 12 },
            { "Noturno", "84.90", 1 } };
        for (var p : novos) {
            planos.cadastrar((String) p[0], new BigDecimal((String) p[1]), (Integer) p[2]);
        }
        var porNome = new HashMap<String, PlanoIdentificador>();
        banco.queryForList("SELECT PLA_ID, PLA_NOME FROM PLA_PLANO").forEach(linha -> porNome.put((String) linha.get("PLA_NOME"),
                new PlanoIdentificador(Objects.requireNonNull(linha.get("PLA_ID")).toString())));
        return porNome;
    }

    /** Matrículas que começaram entre dois e seis meses atrás, com as mensalidades geradas e quase todas pagas. */
    private void matricular(List<AlunoIdentificador> novosAlunos, Map<String, PlanoIdentificador> porNome, LocalDate hoje) {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        String[] escolhidos = { "Mensal", "Trimestral", "Mensal Plus", "Semestral", "Estudante", "Mensal", "Bimestral",
            "Anual", "Estudante", "Mensal Plus", "Mensal", "Estudante" };
        for (int i = 0; i < novosAlunos.size(); i++) {
            var plano = planosRepositorio.buscarPorIdentificador(Objects.requireNonNull(porNome.get(escolhidos[i])));
            var inicio = hoje.minusMonths(2 + i % 5).minusDays(i * 3L % 20);
            adesoes.incluir(AdesaoPlano.aderir(novosAlunos.get(i), plano, inicio));
        }
        adesaoServico.gerarMensalidades();
        var formas = FormaPagamento.values();
        for (int i = 0; i < novosAlunos.size(); i++) {
            var abertas = banco.queryForList("""
                    SELECT m.MEN_ID FROM MEN_MENSALIDADE m JOIN ADP_ADESAO_PLANO a ON a.ADP_ID = m.ADP_ID
                     WHERE a.ALU_ID = ? AND m.MEN_SITUACAO <> 'PAGA' ORDER BY m.MEN_VENCIMENTO
                    """, Long.class, Long.valueOf(novosAlunos.get(i).toString()));
            // Dois alunos ficam com a última mensalidade em aberto, para a inadimplência aparecer nos relatórios.
            int pagar = i % 6 == 5 ? abertas.size() - 1 : abertas.size();
            for (int k = 0; k < pagar; k++) {
                mensalidades.registrarPagamento(new MensalidadeIdentificador(abertas.get(k).toString()), formas[(i + k) % formas.length]);
            }
        }
    }

    /** Entradas e saídas das últimas doze semanas; dois alunos deixam de vir há quase um mês. */
    private void registrarFrequencia(List<AlunoIdentificador> novosAlunos, LocalDate hoje) {
        for (int i = 0; i < novosAlunos.size(); i++) {
            int vezesPorSemana = 2 + i % 3;
            var ultimoDia = i % 7 == 3 ? hoje.minusDays(25) : hoje.minusDays(1);
            for (var dia = hoje.minusWeeks(12); !dia.isAfter(ultimoDia); dia = dia.plusDays(1)) {
                int diaSemana = dia.getDayOfWeek().getValue();
                if (diaSemana > 6 || (diaSemana + i) % 6 >= vezesPorSemana) continue;
                var entrada = ZonedDateTime.of(dia, LocalTime.of(i % 2 == 0 ? 6 + i % 3 : 18 + i % 3, 10 + i * 4 % 40),
                        ParametrosAcademia.FUSO).toInstant();
                var saida = entrada.plus(Duration.ofMinutes(55 + i * 7 % 50));
                acessos.incluir(new RegistroAcesso(Optional.empty(), novosAlunos.get(i), entrada, Optional.of(saida), false));
            }
        }
    }

    private List<PlanoDeTreino> prescreverTreinos(List<AlunoIdentificador> novosAlunos) {
        var exercicios = new HashMap<String, ExercicioIdentificador>();
        banco.queryForList("SELECT EXE_ID, EXE_NOME FROM EXE_EXERCICIO").forEach(linha -> exercicios.put(
                (String) linha.get("EXE_NOME"), new ExercicioIdentificador(Objects.requireNonNull(linha.get("EXE_ID")).toString())));
        java.util.function.Function<String, ExercicioIdentificador> exercicio = nome -> Objects.requireNonNull(exercicios.get(nome), nome);
        var ativos = new ArrayList<PlanoDeTreino>();
        for (int i = 0; i < novosAlunos.size(); i++) {
            como(PERSONAIS[i % PERSONAIS.length], Autorizacao.PERSONAL);
            var objetivo = i % 3 == 2 ? ObjetivoTreino.RESISTENCIA : ObjetivoTreino.HIPERTROFIA;
            int series = objetivo == ObjetivoTreino.RESISTENCIA ? 3 : 4;
            int minimo = objetivo == ObjetivoTreino.RESISTENCIA ? 12 : 8;
            int maximo = objetivo == ObjetivoTreino.RESISTENCIA ? 15 : 12;
            var fator = new BigDecimal(i % 4 + 3).divide(BigDecimal.TEN);
            var divisoes = new ArrayList<DivisaoTreino>();
            divisoes.add(new DivisaoTreino("A - Peito e tríceps", DiaSemana.SEGUNDA, objetivo, List.of(
                    new Serie(exercicio.apply("Supino reto"), series, minimo, maximo, new BigDecimal("100").multiply(fator), 90),
                    new Serie(exercicio.apply("Crucifixo"), series - 1, minimo, maximo, new BigDecimal("40").multiply(fator), 60),
                    new Serie(exercicio.apply("Tríceps na polia"), series - 1, minimo, maximo, new BigDecimal("50").multiply(fator), 60))));
            divisoes.add(new DivisaoTreino("B - Costas e bíceps", DiaSemana.QUARTA, objetivo, List.of(
                    new Serie(exercicio.apply("Puxada frontal"), series, minimo, maximo, new BigDecimal("90").multiply(fator), 90),
                    new Serie(exercicio.apply("Remada curvada"), series - 1, minimo, maximo, new BigDecimal("80").multiply(fator), 75),
                    new Serie(exercicio.apply("Rosca direta"), series - 1, minimo, maximo, new BigDecimal("40").multiply(fator), 60))));
            if (i % 2 == 0) {
                divisoes.add(new DivisaoTreino("C - Pernas e ombros", DiaSemana.SEXTA, objetivo, List.of(
                        new Serie(exercicio.apply("Agachamento livre"), series, minimo, maximo, new BigDecimal("120").multiply(fator), 120),
                        new Serie(exercicio.apply("Leg press"), series - 1, minimo, maximo, new BigDecimal("200").multiply(fator), 90),
                        new Serie(exercicio.apply("Desenvolvimento"), series - 1, minimo, maximo, new BigDecimal("50").multiply(fator), 75))));
            }
            var nome = objetivo == ObjetivoTreino.RESISTENCIA ? "Resistência muscular" : "Hipertrofia " + (divisoes.size() == 3 ? "ABC" : "AB");
            var plano = planosDeTreino.criar(novosAlunos.get(i), nome, divisoes.size(), divisoes);
            ativos.add(planosDeTreino.ativar(plano.getIdentificador().orElseThrow()));
        }
        return ativos;
    }

    /** Execuções das últimas oito semanas nos dias das divisões, com a carga subindo aos poucos. */
    private void registrarExecucoes(List<PlanoDeTreino> planosAtivos, LocalDate hoje) {
        for (int i = 0; i < planosAtivos.size(); i++) {
            var plano = planosAtivos.get(i);
            for (int semana = 8; semana >= 1; semana--) {
                var inicioSemana = hoje.minusWeeks(semana).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                for (var divisao : plano.getDivisoes()) {
                    var data = inicioSemana.plusDays(divisao.dia().ordinal());
                    if (semana % 4 == i % 4 && divisao.dia() == DiaSemana.SEXTA) continue;
                    var instante = ZonedDateTime.of(data, LocalTime.of(18, 30), ParametrosAcademia.FUSO).toInstant();
                    for (var serie : divisao.series()) {
                        // Alguns alunos ficam parados na mesma carga, para a recomendação de troca de exercício aparecer.
                        var progresso = i % 5 == 4 ? BigDecimal.ZERO : new BigDecimal(8 - semana).multiply(new BigDecimal("0.5"));
                        var carga = serie.carga().multiply(new BigDecimal("0.8")).add(progresso).setScale(1, java.math.RoundingMode.HALF_UP);
                        int repeticoes = i % 5 == 4 ? serie.repeticoesMinimas() : Math.min(serie.repeticoesMaximas(), serie.repeticoesMinimas() + 8 - semana);
                        execucoes.incluir(ExecucaoDeExercicio.registrar(plano.getAluno(), plano.getIdentificador().orElseThrow(),
                                divisao.dia(), serie.exercicio(), serie.quantidade(), repeticoes, carga, instante));
                    }
                }
            }
        }
    }

    /** Três avaliações por aluno, com dois meses entre elas, e uma meta para cada um. */
    private void avaliarFisicamente(List<AlunoIdentificador> novosAlunos, LocalDate hoje) {
        for (int i = 0; i < novosAlunos.size(); i++) {
            como(PERSONAIS[i % PERSONAIS.length], Autorizacao.PERSONAL);
            var aluno = novosAlunos.get(i);
            var emagrecer = ALUNOS[i][5].equals("EMAGRECIMENTO");
            var peso = new BigDecimal(emagrecer ? 84 + i : 66 + i);
            var cintura = new BigDecimal(emagrecer ? 96 + i : 78 + i % 5);
            var altura = new BigDecimal(158 + i * 2);
            for (int k = 0; k < 3; k++) {
                var data = hoje.minusDays(150 - k * 60L + i);
                var variacao = new BigDecimal(k * (emagrecer ? -2 : 1));
                avaliacoesFisicas.registrar(aluno, data, peso.add(variacao), altura, List.of(
                        new MedidaCorporal(IndicadorFisico.CINTURA, cintura.add(variacao.multiply(new BigDecimal("1.5")))),
                        new MedidaCorporal(IndicadorFisico.QUADRIL, new BigDecimal(98 + i % 6)),
                        new MedidaCorporal(IndicadorFisico.BRACO, new BigDecimal(30 + i % 4).add(variacao.negate().max(BigDecimal.ZERO)))));
            }
            var indicador = emagrecer ? IndicadorFisico.CINTURA : IndicadorFisico.PESO;
            var alvo = emagrecer ? cintura.subtract(new BigDecimal("8")) : peso.add(new BigDecimal("4"));
            metas.criar(aluno, indicador, alvo, hoje.minusDays(10), hoje.plusMonths(3));
        }
    }

    private void definirPerfis(List<AlunoIdentificador> novosAlunos) {
        for (int i = 0; i < novosAlunos.size(); i++) {
            como(ALUNOS[i][1], Autorizacao.USUARIO);
            var dias = i % 2 == 0 ? List.of("SEGUNDA", "QUARTA", "SEXTA") : List.of("TERCA", "QUINTA", "SABADO");
            perfis.salvarDadosDeTreino(ALUNOS[i][5], ALUNOS[i][6], dias, LocalTime.of(i % 2 == 0 ? 6 : 18, 0),
                    LocalTime.of(i % 2 == 0 ? 9 : 21, 0));
            if (i % 4 == 1) perfis.registrarRestricao("JOELHO", "Condromalácia patelar, evitar impacto");
            if (i % 5 == 3) perfis.registrarRestricao("OMBRO", "Tendinite no ombro direito");
        }
    }

    /** Novos armários na ala B, uma reserva ativa por aluno e o histórico de usos encerrados e cancelados. */
    private void cadastrarArmariosEReservas(List<AlunoIdentificador> novosAlunos, LocalDate hoje) {
        String[] locais = { "Ala Vestiário B · Piso térreo", "Ala Vestiário B · Primeiro andar" };
        String[] descricoes = { "Tamanho padrão", "Próximo aos chuveiros", "Superior / Alto", "Inferior", "Com tomada para carregador" };
        for (int i = 1; i <= 12; i++) {
            armarios.incluir(new Armario(new ArmarioCodigo("B-%02d".formatted(i)), locais[i / 7], descricoes[i % descricoes.length]));
        }
        var agora = ZonedDateTime.now(relogio.withZone(ParametrosAcademia.FUSO));
        var proximaHora = agora.truncatedTo(ChronoUnit.HOURS).plusHours(1);
        var data = proximaHora.getHour() >= 6 && proximaHora.getHour() <= 19 ? proximaHora.toLocalDate() : hoje.plusDays(1);
        int hora = data.equals(proximaHora.toLocalDate()) && proximaHora.getHour() >= 6 ? proximaHora.getHour() : 7;
        for (int i = 0; i < novosAlunos.size(); i++) {
            var armario = new ArmarioCodigo("B-%02d".formatted(i + 1));
            var aluno = novosAlunos.get(i);
            for (int k = 1; k <= 3; k++) {
                var dia = hoje.minusDays(k * 6L + i);
                var periodo = PeriodoReserva.criar(dia, 7 + (i + k) % 12, 1 + k % 3);
                var confirmada = ReservaArmario.confirmar(aluno, armario, periodo.inicio().minus(Duration.ofMinutes(20)), periodo);
                var finalizada = k == 2 ? confirmada.cancelar(aluno, periodo.inicio().minus(Duration.ofMinutes(5)))
                        : confirmada.encerrar(aluno, periodo.inicio().plus(Duration.ofMinutes(50)));
                reservasRepositorio.incluir(finalizada);
            }
            como(ALUNOS[i][1], Autorizacao.USUARIO);
            reservas.reservar(armario, data, Math.min(hora, 19), 1 + i % 3);
        }
    }

    /**
     * Professores avaliados, sessões concluídas nas últimas semanas e avaliações com notas variadas. Os perfis
     * avaliados são os dos profissionais da equipe, criados pelo próprio cadastro; aqui só ganham biografia.
     */
    private void avaliarProfessores(List<AlunoIdentificador> novosAlunos, List<ProfissionalIdentificador> equipe,
            LocalDate hoje) {
        var ids = new ArrayList<ProfessorIdentificador>();
        for (var p : PROFESSORES) {
            for (int j = 0; j < PROFISSIONAIS.length; j++) {
                if (!PROFISSIONAIS[j][0].equals(p[0])) continue;
                var perfil = professores.buscarPorProfissional(equipe.get(j)).orElseThrow(
                        () -> new IllegalStateException("O profissional " + p[0] + " não tem perfil no quadro de professores"));
                professores.alterar(new Professor(perfil.identificador(), perfil.profissional(), perfil.nome(), p[1], p[2], false));
                ids.add(perfil.identificador().orElseThrow());
            }
        }
        for (int i = 0; i < novosAlunos.size(); i++) {
            como(ALUNOS[i][1], Autorizacao.USUARIO);
            for (int k = 0; k < 2; k++) {
                var professor = ids.get((i + k * 3) % ids.size());
                var inicio = ZonedDateTime.of(hoje.minusDays(3L + k * 9 + i % 4), LocalTime.of(18, 0), ParametrosAcademia.FUSO).toInstant();
                var treino = treinos.incluir(new Treino(Optional.empty(), novosAlunos.get(i), professor,
                        k == 0 ? "Treino de musculação" : "Treino funcional", inicio, inicio.plus(Duration.ofMinutes(60)), true, false));
                if (k == 1 && i % 3 == 0) continue;
                int base = 2 + (i + k) % 4;
                var notas = new NotasAvaliacao(Math.min(5, base + 1), base, Math.min(5, base + 2), Math.min(5, base + 1), base);
                Optional<String> comentario = (i + k) % 3 == 0 ? Optional.empty() : Optional.of(COMENTARIOS[(i + k) % COMENTARIOS.length]);
                avaliacoesProfessor.avaliar(treino.identificador().orElseThrow(), notas, comentario);
            }
        }
    }

    /** Cinco grupos com membros que aceitaram o convite e um treino proposto para a próxima semana. */
    private void organizarGrupos(List<AlunoIdentificador> novosAlunos, List<AulaIdentificador> turmas) {
        String[] nomes = { "Treino das Quintas", "Pernas de Aço", "Corrida da Jaqueira", "Madrugadores", "Força Total",
            "Turma do Funcional", "Bike e Café", "Projeto Verão", "Core Forte", "Treino em Família" };
        for (int g = 0; g < nomes.length; g++) {
            int organizador = g;
            var convidados = List.of(novosAlunos.get((g + 1) % novosAlunos.size()), novosAlunos.get((g + 2) % novosAlunos.size()));
            como(ALUNOS[organizador][1], Autorizacao.USUARIO);
            var grupo = grupos.criar(new NomeGrupo(nomes[g]), convidados);
            var id = grupo.getIdentificador().orElseThrow();
            for (var convite : gruposRepositorio.buscarPorIdentificador(id).getConvites()) {
                var indice = novosAlunos.indexOf(convite.aluno());
                if (convite.aluno().equals(convidados.get(1)) && g % 3 == 2) continue;
                como(ALUNOS[indice][1], Autorizacao.USUARIO);
                grupos.responderGrupo(id, convite.identificador().orElseThrow(), true);
            }
            // O treino é marcado em uma aula da grade em que nem o organizador nem os convidados já estão inscritos:
            // o aluno i se inscreve nas turmas i e i + 3, e o grupo g usa a turma g + 7.
            como(ALUNOS[organizador][1], Autorizacao.USUARIO);
            grupos.propor(id, turmas.get((g + 7) % turmas.size()));
            var treino = gruposRepositorio.buscarPorIdentificador(id).getTreinos().getLast();
            for (var convite : treino.convites()) {
                if (convite.aluno().equals(novosAlunos.get(organizador)) || g % 2 == 1) continue;
                var indice = novosAlunos.indexOf(convite.aluno());
                como(ALUNOS[indice][1], Autorizacao.USUARIO);
                grupos.responderTreino(id, treino.identificador().orElseThrow(), convite.identificador().orElseThrow(), true);
            }
        }
    }

    private void cadastrarEquipamentos(LocalDate hoje) {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        Object[][] itens = {
            { "Esteira ergométrica", TipoEquipamento.CARDIO, "Movement", "RT250", AreaEquipamento.CARDIO, 90 },
            { "Bicicleta ergométrica vertical", TipoEquipamento.CARDIO, "Johnson", "C7", AreaEquipamento.CARDIO, 120 },
            { "Elíptico", TipoEquipamento.CARDIO, "Matrix", "E30", AreaEquipamento.CARDIO, 120 },
            { "Leg press 45°", TipoEquipamento.MUSCULACAO, "Physicus", "LP45", AreaEquipamento.MUSCULACAO, 60 },
            { "Cadeira extensora", TipoEquipamento.MUSCULACAO, "Righetto", "CE-200", AreaEquipamento.MUSCULACAO, 60 },
            { "Cross-over", TipoEquipamento.MUSCULACAO, "Physicus", "CO-12", AreaEquipamento.MUSCULACAO, 45 },
            { "Banco supino reto", TipoEquipamento.MUSCULACAO, "Righetto", "BS-10", AreaEquipamento.MUSCULACAO, 180 },
            { "Smith machine", TipoEquipamento.MUSCULACAO, "Matrix", "G1-SM", AreaEquipamento.MUSCULACAO, 60 },
            { "Kit de kettlebells", TipoEquipamento.FUNCIONAL, "Polimet", "KB-8", AreaEquipamento.FUNCIONAL, 180 },
            { "Remo indoor", TipoEquipamento.CARDIO, "Concept2", "RowErg", AreaEquipamento.FUNCIONAL, 90 },
            { "Plataforma vibratória", TipoEquipamento.FUNCIONAL, "Kikos", "PV-300", AreaEquipamento.FUNCIONAL, 120 },
        };
        String[][] defeitos = {
            { "Esteira trava ao aumentar a velocidade", "A lona para por alguns segundos acima de 12 km/h." },
            { "Selim solto", "O ajuste de altura do selim não trava." },
            { "Ruído no pedal esquerdo", "Estalo a cada volta do pedal esquerdo." },
            { "Cabo de aço desfiando", "O cabo do lado direito apresenta fios soltos." },
            { "Estofado rasgado", "Rasgo de 10 cm no encosto." },
            { "Polia com folga", "A polia superior balança durante o movimento." },
            { "Pino de regulagem emperrado", "O pino da altura do suporte não entra até o fim." },
            { "Trava de segurança falhando", "A trava da barra não segura na terceira posição." },
            { "Alça de kettlebell solta", "Kettlebell de 16 kg com a alça girando." },
            { "Monitor do remo sem leitura", "O painel não mostra distância nem ritmo." },
        };
        for (int i = 0; i < itens.length; i++) {
            var item = itens[i];
            var dados = new DadosEquipamento("PAT-%04d".formatted(2210 + i), Optional.of("SN%06d".formatted(482100 + i * 37)),
                    (String) item[0], (TipoEquipamento) item[1], (String) item[2], (String) item[3], hoje.minusMonths(6 + i * 2L),
                    (Integer) item[5]);
            var equipamento = equipamentos.cadastrar(dados, (AreaEquipamento) item[4]);
            var id = equipamento.getIdentificador().orElseThrow();
            if (i == itens.length - 1) continue;
            inspecoes.inspecionar(id, hoje.minusDays(i), i % 4 == 3 ? ResultadoInspecao.APROVADO_COM_OBSERVACAO : ResultadoInspecao.APROVADO,
                    (AreaEquipamento) item[4], SituacaoEquipamento.DISPONIVEL,
                    i % 4 == 3 ? Optional.of("Lubrificar as guias na próxima visita") : Optional.empty());
            var gravidade = GravidadeProblema.values()[i % 3];
            var problema = problemas.registrar(id, new DadosProblema(defeitos[i][0], defeitos[i][1], gravidade, false, Optional.empty(),
                    hoje.minusDays(i % 5)));
            var ordem = ordens.abrir(problema.getIdentificador().orElseThrow(), new DadosOrdem(
                    i % 2 == 0 ? "Carlos Técnico Fitness" : "Manutenção Recife Equipamentos", "Avaliação no local: " + defeitos[i][1],
                    Optional.of(new BigDecimal(150 + i * 45))));
            if (i % 3 == 1) ordens.iniciar(ordem.getIdentificador().orElseThrow(), hoje);
        }
    }

    private List<AulaIdentificador> agendarAulas(List<AlunoIdentificador> novosAlunos, List<ProfissionalIdentificador> equipe, LocalDate hoje) {
        // Título, modalidade (atendida pelo professor), posição do professor na equipe, dia útil a partir de segunda e hora;
        // o horário cabe no turno do professor (manhã 6h-13h, noite 14h-21h), como exige a grade (F013).
        Object[][] turmas = { { "Pilates de solo", "Pilates", 4, 0, 8 }, { "Spinning 45", "Ciclismo indoor", 5, 0, 19 },
            { "Funcional em circuito", "Funcional", 0, 1, 9 }, { "Alongamento", "Alongamento", 7, 1, 19 },
            { "HIIT 30", "Funcional", 1, 2, 18 }, { "Abdominal e core", "Mobilidade", 4, 2, 10 },
            { "Corrida na esteira", "Corrida", 6, 3, 8 }, { "Yoga flow", "Mobilidade", 7, 3, 19 },
            { "Jump", "Aeróbico", 3, 4, 18 }, { "Ritmos", "Dança", 3, 4, 20 } };
        var segunda = hoje.with(TemporalAdjusters.next(DayOfWeek.MONDAY)).plusWeeks(1);
        var criadas = new ArrayList<AulaIdentificador>();
        for (int t = 0; t < turmas.length; t++) {
            como(GESTOR, Autorizacao.ADMINISTRADOR);
            var inicio = LocalTime.of((int) turmas[t][4], 0);
            var dia = segunda.plusDays((int) turmas[t][3]);
            var professor = equipe.get((int) turmas[t][2]);
            criadas.add(aulas.cadastrar(new DadosAula((String) turmas[t][0], (String) turmas[t][1], Optional.of("Turma aberta a todos os níveis."), dia,
                    new PeriodoAula(inicio, inicio.plusMinutes(50)), 12 + t % 3 * 4, professor)).identificador().orElseThrow());
        }
        for (int i = 0; i < novosAlunos.size(); i++) {
            como(ALUNOS[i][1], Autorizacao.USUARIO);
            aulas.inscrever(criadas.get(i % criadas.size()));
            aulas.inscrever(criadas.get((i + 3) % criadas.size()));
        }
        return criadas;
    }

    private void lancarDesafios(List<AlunoIdentificador> novosAlunos, List<ProfissionalIdentificador> equipe, LocalDate hoje) {
        String[] titulos = { "Novembro sem desculpas", "Cintura fina", "Desafio dos 30 dias", "Verão no Recife", "Menos 3 quilos",
            "Projeto Carnaval", "Barriga zero", "Desafio de fim de ano", "Recomeço de janeiro", "Primavera ativa" };
        var indicadores = IndicadorDesafio.values();
        for (int d = 0; d < titulos.length; d++) {
            como(GESTOR, Autorizacao.ADMINISTRADOR);
            var inicio = d < 4 ? hoje.minusDays(d) : hoje.minusDays(60L + d * 10);
            var vigencia = new VigenciaDesafio(inicio, inicio.plusDays(30));
            var indicador = indicadores[d % indicadores.length];
            var desafio = desafios.criar(new DadosDesafio(titulos[d], indicador, vigencia)).identificador().orElseThrow();
            if (d >= 4) continue;
            for (int k = 0; k < 3; k++) {
                int i = (d * 3 + k) % novosAlunos.size();
                como(GESTOR, Autorizacao.ADMINISTRADOR);
                desafios.registrarAvaliacao(desafio, novosAlunos.get(i), equipe.get(k), TipoAvaliacaoDesafio.INICIAL,
                        new BigDecimal(70 + i), new BigDecimal(82 + i), new BigDecimal("24.5"));
                var meta = switch (indicador) {
                    case PESO -> new BigDecimal(66 + i);
                    case CINTURA -> new BigDecimal(78 + i);
                    case GORDURA_CORPORAL -> new BigDecimal("21.0");
                };
                como(ALUNOS[i][1], Autorizacao.USUARIO);
                desafios.inscrever(desafio, indicador.name(), meta);
            }
        }
    }

    private void definirMetasDaAcademia(LocalDate hoje) {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        var inicioMes = hoje.withDayOfMonth(1);
        var fimMes = inicioMes.plusMonths(1).minusDays(1);
        Object[][] metasDoMes = { { IndicadorAcademia.ALUNOS_ATIVOS, "60" }, { IndicadorAcademia.NOVAS_MATRICULAS, "12" },
            { IndicadorAcademia.REATIVACOES, "4" }, { IndicadorAcademia.FREQUENCIA_MEDIA, "2.5" }, { IndicadorAcademia.TAXA_EVASAO, "5" },
            { IndicadorAcademia.TAXA_RENOVACAO, "80" }, { IndicadorAcademia.RECEITA_LIQUIDA, "9500" },
            { IndicadorAcademia.TAXA_INADIMPLENCIA, "8" }, { IndicadorAcademia.ALUNOS_EM_RISCO, "5" } };
        for (var meta : metasDoMes) {
            metasAcademia.cadastrar((IndicadorAcademia) meta[0], new BigDecimal((String) meta[1]), inicioMes, fimMes);
        }
        metasAcademia.cadastrar(IndicadorAcademia.NOVAS_MATRICULAS, new BigDecimal("15"), fimMes.plusDays(1), fimMes.plusMonths(1));
    }

    private void gerarRelatorios(LocalDate hoje) {
        como(GESTOR, Autorizacao.ADMINISTRADOR);
        var inicioMes = hoje.withDayOfMonth(1);
        var mesAnterior = inicioMes.minusMonths(1);
        var ontem = hoje.minusDays(1);
        Object[][] pedidos = {
            { TipoRelatorio.DESEMPENHO_GERAL, mesAnterior, inicioMes.minusDays(1), Agrupamento.SEMANA },
            { TipoRelatorio.MATRICULAS_EVASAO, hoje.minusMonths(3), ontem, Agrupamento.MES },
            { TipoRelatorio.FREQUENCIA_OCUPACAO, mesAnterior, inicioMes.minusDays(1), Agrupamento.SEMANA },
            { TipoRelatorio.FREQUENCIA_OCUPACAO, inicioMes, ontem, Agrupamento.DIA },
            { TipoRelatorio.RECEITA_INADIMPLENCIA, hoje.minusMonths(3), ontem, Agrupamento.MES },
            { TipoRelatorio.DESEMPENHO_PERSONAIS, mesAnterior, ontem, Agrupamento.SEMANA },
            { TipoRelatorio.RISCO_EVASAO, hoje.minusMonths(2), ontem, Agrupamento.SEMANA },
            { TipoRelatorio.ADESAO_TREINOS, hoje.minusMonths(2), ontem, Agrupamento.SEMANA },
            { TipoRelatorio.METAS_ACADEMIA, inicioMes, ontem, Agrupamento.SEMANA },
            { TipoRelatorio.DESEMPENHO_GERAL, hoje.minusMonths(3), ontem, Agrupamento.MES },
        };
        for (var p : pedidos) {
            try {
                relatorios.gerar((TipoRelatorio) p[0], (LocalDate) p[1], (LocalDate) p[2], (Agrupamento) p[3], FiltrosRelatorio.nenhum(), true);
            } catch (IllegalStateException | IllegalArgumentException e) {
                LOG.info("Relatório {} não gerado na carga: {}", p[0], e.getMessage());
            }
        }
    }

    private void gerarRecomendacoes(List<AlunoIdentificador> novosAlunos) {
        for (int i = 0; i < novosAlunos.size(); i++) {
            como(ALUNOS[i][1], Autorizacao.USUARIO);
            recomendacoes.gerar();
        }
    }

    private static void como(String usuario, Autorizacao papel) {
        SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(usuario, null,
                List.of(new SimpleGrantedAuthority(papel.name()))));
    }

    /** CPF fictício: completa os nove primeiros dígitos com os verificadores. */
    static String cpf(String noveDigitos) {
        var digitos = new int[11];
        for (int i = 0; i < 9; i++) digitos[i] = noveDigitos.charAt(i) - '0';
        for (int k = 9; k <= 10; k++) {
            int soma = 0;
            for (int i = 0; i < k; i++) soma += digitos[i] * (k + 1 - i);
            int resto = soma * 10 % 11;
            digitos[k] = resto == 10 ? 0 : resto;
        }
        var cpf = new StringBuilder();
        for (int d : digitos) cpf.append(d);
        return cpf.toString();
    }
}
