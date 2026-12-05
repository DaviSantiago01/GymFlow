package br.edu.cesar.treinoconecta.treinoconectacore.ui.backend.core.aulasdesafios;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.UserRequestPostProcessor;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:gestao-aulas;DB_CLOSE_DELAY=-1",
        "spring.jpa.properties.hibernate.jdbc.time_zone=Pacific/Auckland",
        "treino.reservas.agendamento=false", "treino.grupos.agendamento=false"})
@Sql(executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS, statements = {
        """
        insert into PRF_PROFISSIONAL (PRF_ID, PRF_NOME, PRF_CPF, PRF_CREF, PRF_CONTATO,
            PRF_PROFESSOR, PRF_PERSONAL_TRAINER, PRF_SITUACAO)
        values (9, 'Gustavo Barros', '34869257092', '082931-G/PE', 'gustavo@example.test', true, false, 'ATIVO');
        """,
        "insert into PES_PROFISSIONAL_ESPECIALIDADE values (9, 'corrida', 'Corrida')",
        """
        insert into DSP_DISPONIBILIDADE_PROFISSIONAL (PRF_ID, DSP_DIA, DSP_INICIO, DSP_FIM)
        values (9, 'MONDAY', time '06:00:00', time '12:00:00');
        """})
class GestaoAulasIntegracaoTest {
    private static final String AULAS = "/backend/core/aulas-desafios/aulas";
    private static final String CHOQUE = "O professor já possui aula sobreposta nesse dia.";

    @Autowired private WebApplicationContext contexto;
    @Autowired private JdbcTemplate banco;
    private MockMvc mvc;

    @BeforeEach
    void preparar() {
        mvc = MockMvcBuilders.webAppContextSetup(contexto).apply(springSecurity()).build();
        banco.update("delete from AUL_AULA");
        banco.update("""
                insert into AUL_AULA (AUL_ID, AUL_TITULO, AUL_MODALIDADE, AUL_DATA, AUL_INICIO, AUL_FIM, AUL_LIMITE, PRF_ID)
                values (35, 'Corrida com Gustavo', 'Corrida', date '2026-12-07', time '07:00:00', time '07:50:00', 15, 9)
                """);
    }

    @Test
    void bloqueiaCadastroComSobreposicaoPermiteHorarioContiguoEIgnoraAulaCancelada() throws Exception {
        mvc.perform(post(AULAS).with(gestor()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(aula("07:15", "07:45", 14)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(CHOQUE));

        mvc.perform(post(AULAS).with(gestor()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(aula("07:50", "08:30", 14)))
                .andExpect(status().isOk());

        mvc.perform(post(AULAS + "/35/cancelar").with(gestor()).with(csrf()))
                .andExpect(status().isOk());
        mvc.perform(post(AULAS).with(gestor()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(aula("07:15", "07:45", 14)))
                .andExpect(status().isOk());
    }

    @Test
    void editaLimiteMantendoHorarioERejeitaMudancaParaHorarioDeOutraAula() throws Exception {
        mvc.perform(put(AULAS + "/35").with(gestor()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(aula("07:00", "07:50", 14)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identificador").value(35))
                .andExpect(jsonPath("$.limite").value(14));

        mvc.perform(post(AULAS).with(gestor()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(aula("08:00", "09:00", 15)))
                .andExpect(status().isOk());
        mvc.perform(put(AULAS + "/35").with(gestor()).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(aula("08:15", "08:45", 12)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensagem").value(CHOQUE));

        mvc.perform(get(AULAS + "/35").with(gestor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio").value("07:00:00"))
                .andExpect(jsonPath("$.limite").value(14));
    }

    private static UserRequestPostProcessor gestor() {
        return user("gestor").authorities(new SimpleGrantedAuthority("ADMINISTRADOR"));
    }

    private static String aula(String inicio, String fim, int limite) {
        return """
                {"titulo":"Corrida com Gustavo","modalidade":"Corrida","data":"2026-12-07",
                 "inicio":"%s","fim":"%s","limite":%d,"professor":9}
                """.formatted(inicio, fim, limite);
    }
}
