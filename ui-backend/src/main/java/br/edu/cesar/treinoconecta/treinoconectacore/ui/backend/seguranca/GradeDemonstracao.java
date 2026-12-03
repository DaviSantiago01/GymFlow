package br.edu.cesar.treinoconecta.treinoconectacore.ui.backend.seguranca;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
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
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.AulaServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.DadosAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.aula.PeriodoAula;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.DisponibilidadeProfissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Especialidade;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.Profissional;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.ProfissionalServico;
import br.edu.cesar.treinoconecta.treinoconectacore.dominio.core.profissional.spi.IProfissionalRepositorio;

/**
 * Exemplos de desenvolvimento para a grade: dá modalidades (especialidades do cadastro) aos profissionais de exemplo,
 * completa a disponibilidade de quem não tem e mantém, para cada professor ativo com modalidade, uma aula por dia de
 * disponibilidade nas próximas duas semanas. Assim o aluno sempre encontra aulas para agendar e para treinar em grupo.
 * Tudo passa pelos serviços de domínio e é idempotente: dias em que o professor já tem aula ficam como estão.
 */
@Component
@Profile("desenvolvimento & !producao")
public class GradeDemonstracao {
    private static final Logger LOG = LoggerFactory.getLogger(GradeDemonstracao.class);
    static final int DIAS = 14;
    private static final String GESTOR = "gestor";

    /** Modalidades de cada profissional de exemplo, garantidas como especialidades no cadastro. */
    static final Map<String, List<String>> MODALIDADES = Map.of(
            "Thiago Nascimento", List.of("Musculação", "Funcional"),
            "Patrícia Gomes", List.of("Funcional", "Aeróbico"),
            "Rodrigo Farias", List.of("Musculação", "Hipertrofia"),
            "Fernanda Lopes", List.of("Aeróbico", "Dança"),
            "Marcelo Vasconcelos", List.of("Pilates", "Mobilidade"),
            "Aline Cavalcanti", List.of("Ciclismo indoor"),
            "Gustavo Barros", List.of("Corrida"),
            "Renata Queiroz", List.of("Alongamento", "Mobilidade"),
            "Bruno Almeida", List.of("Musculação"),
            "Larissa Menezes", List.of("Funcional", "Pilates"));

    /** Horários de quem foi cadastrado sem disponibilidade (ou só com um dia). */
    private static final Map<String, List<Object[]>> HORARIOS = Map.of(
            "Bruno Almeida", List.of(new Object[] { DayOfWeek.WEDNESDAY, 17, 21 }, new Object[] { DayOfWeek.FRIDAY, 17, 21 }),
            "Larissa Menezes", List.of(new Object[] { DayOfWeek.TUESDAY, 7, 12 }, new Object[] { DayOfWeek.THURSDAY, 7, 12 },
                    new Object[] { DayOfWeek.SATURDAY, 8, 12 }));

    private final JdbcTemplate banco;
    private final TransactionTemplate transacao;
    private final Clock relogio;
    private final IProfissionalRepositorio profissionais;
    private final ProfissionalServico cadastro;
    private final AulaServico aulas;

    public GradeDemonstracao(JdbcTemplate banco, PlatformTransactionManager gerenciador, Clock relogio,
            IProfissionalRepositorio profissionais, ProfissionalServico cadastro, AulaServico aulas) {
        this.banco = Objects.requireNonNull(banco);
        this.transacao = new TransactionTemplate(Objects.requireNonNull(gerenciador));
        this.relogio = Objects.requireNonNull(relogio);
        this.profissionais = Objects.requireNonNull(profissionais);
        this.cadastro = Objects.requireNonNull(cadastro);
        this.aulas = Objects.requireNonNull(aulas);
    }

    public void carregar() {
        try {
            SecurityContextHolder.getContext().setAuthentication(UsernamePasswordAuthenticationToken.authenticated(GESTOR, null,
                    List.of(new SimpleGrantedAuthority(Autorizacao.ADMINISTRADOR.name()))));
            transacao.executeWithoutResult(estado -> completarCadastro());
            int criadas = Objects.requireNonNull(transacao.execute(estado -> agendar()));
            LOG.info("Grade de demonstração: {} aula(s) nova(s) nos próximos {} dias", criadas, DIAS);
        } catch (RuntimeException e) {
            LOG.warn("A grade de demonstração não foi completada", e);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private void completarCadastro() {
        for (var profissional : profissionais.professoresAtivos()) {
            var id = profissional.getIdentificador().orElseThrow();
            for (var modalidade : MODALIDADES.getOrDefault(profissional.getNome(), List.of())) {
                var especialidade = new Especialidade(modalidade);
                if (!profissionais.buscarPorIdentificador(id).getEspecialidades().contains(especialidade))
                    cadastro.adicionarEspecialidade(id, especialidade);
            }
            for (var horario : HORARIOS.getOrDefault(profissional.getNome(), List.of())) {
                var dia = (DayOfWeek) horario[0];
                if (profissionais.buscarPorIdentificador(id).getDisponibilidades().stream().noneMatch(d -> d.getDia() == dia))
                    cadastro.adicionarDisponibilidade(id, dia, LocalTime.of((int) horario[1], 0), LocalTime.of((int) horario[2], 0));
            }
        }
    }

    private int agendar() {
        var agora = LocalDateTime.now(relogio.withZone(ParametrosAcademia.FUSO));
        int criadas = 0;
        for (var professor : profissionais.professoresAtivos()) {
            var modalidades = professor.getEspecialidades().stream().map(Especialidade::getNome)
                    .filter(m -> MODALIDADES.getOrDefault(professor.getNome(), List.of()).contains(m)).toList();
            if (modalidades.isEmpty()) modalidades = professor.getEspecialidades().stream().map(Especialidade::getNome).toList();
            if (modalidades.isEmpty()) continue;
            for (int d = 0; d < DIAS; d++) {
                var data = agora.toLocalDate().plusDays(d);
                var janela = janela(professor, data);
                if (janela.isEmpty() || jaTemAula(professor, data)) continue;
                var inicio = janela.get().getInicio().plusHours(1);
                if (inicio.plusMinutes(50).isAfter(janela.get().getFim())) inicio = janela.get().getInicio();
                if (!LocalDateTime.of(data, inicio).isAfter(agora.plusHours(1))) continue;
                var modalidade = modalidades.get(data.getDayOfYear() % modalidades.size());
                aulas.cadastrar(new DadosAula(modalidade + " com " + professor.getNome().split(" ")[0], modalidade,
                        Optional.of("Turma aberta a todos os níveis."), data, new PeriodoAula(inicio, inicio.plusMinutes(50)), 15,
                        professor.getIdentificador().orElseThrow()));
                criadas++;
            }
        }
        return criadas;
    }

    private static Optional<DisponibilidadeProfissional> janela(Profissional professor, LocalDate data) {
        return professor.getDisponibilidades().stream().filter(d -> d.getDia() == data.getDayOfWeek())
                .min((a, b) -> a.getInicio().compareTo(b.getInicio()));
    }

    private boolean jaTemAula(Profissional professor, LocalDate data) {
        return Objects.requireNonNull(banco.queryForObject(
                "select count(*) from AUL_AULA where PRF_ID = ? and AUL_DATA = ? and AUL_STATUS = 'ABERTA'", Long.class,
                Long.valueOf(professor.getIdentificador().orElseThrow().toString()), data)) > 0;
    }
}
