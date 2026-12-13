package br.com.apoiaela.support;

import br.com.apoiaela.accounts.AccountService;
import br.com.apoiaela.config.SecurityConfig;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.support.dto.SupportProgramRequestDTO;
import br.com.apoiaela.support.dto.SupportProgramResponseDTO;
import br.com.apoiaela.support.dto.SupportProgramSummaryDTO;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SupportProgramController.class)
@Import(SecurityConfig.class)
class SupportProgramControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupportProgramService service;

    @MockitoBean
    private AccountService accountService;

    @Test
    void listaApoiosSemLoginComFiltros() throws Exception {
        var apoio = new SupportProgramSummaryDTO(
                1L,
                "Atendimento jurídico",
                "Instituição exemplo",
                SupportType.FREE_PROGRAM,
                Category.LEGAL,
                "Orientação jurídica gratuita",
                CoverageType.MUNICIPAL,
                "Canoas"
        );

        when(service.findAll(Category.LEGAL, "Canoas"))
                .thenReturn(List.of(apoio));

        mockMvc.perform(get("/api/support")
                        .param("category", "LEGAL")
                        .param("city", "Canoas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].title")
                        .value("Atendimento jurídico"))
                .andExpect(jsonPath("$[0].type").value("FREE_PROGRAM"))
                .andExpect(jsonPath("$[0].category").value("LEGAL"))
                .andExpect(jsonPath("$[0].city").value("Canoas"));

        verify(service).findAll(Category.LEGAL, "Canoas");
    }

    @Test
    void listaVaziaRetorna200() throws Exception {
        when(service.findAll(null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/support"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(service).findAll(null, null);
    }

    @Test
    void consultaDetalhesSemLogin() throws Exception {
        var detalhes = new SupportProgramResponseDTO(
                1L,
                "Atendimento jurídico",
                "Instituição exemplo",
                SupportType.FREE_PROGRAM,
                Category.LEGAL,
                "Orientação jurídica gratuita",
                CoverageType.MUNICIPAL,
                "Canoas",
                "Mulheres maiores de 18 anos",
                "Agendar pelo telefone",
                "51999999999",
                null,
                "contato@exemplo.org",
                "https://exemplo.org"
        );

        when(service.findById(1L)).thenReturn(detalhes);

        mockMvc.perform(get("/api/support/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Atendimento jurídico"))
                .andExpect(jsonPath("$.eligibilityCriteria")
                        .value("Mulheres maiores de 18 anos"))
                .andExpect(jsonPath("$.accessInstructions")
                        .value("Agendar pelo telefone"))
                .andExpect(jsonPath("$.email")
                        .value("contato@exemplo.org"));

        verify(service).findById(1L);
    }

    @Test
    void detalheInexistenteOuInativoRetorna404() throws Exception {
        when(service.findById(999L)).thenThrow(
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Support program not found"
                )
        );

        mockMvc.perform(get("/api/support/999"))
                .andExpect(status().isNotFound());

        verify(service).findById(999L);
    }

    @Test
    void somenteAdministradorPodeCriarApoioGratuito() throws Exception {
        mockMvc.perform(post("/api/support")
                        .with(user("provider").roles("PROFESSIONAL"))
                        .with(csrf())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());

        var response = new SupportProgramResponseDTO(
                2L, "Apoio local", "Instituição", SupportType.FREE_PROGRAM, Category.LEGAL,
                "Descrição", CoverageType.MUNICIPAL, "Canoas", "Critérios", "Como acessar",
                null, null, null, "https://example.org"
        );
        when(service.create(org.mockito.ArgumentMatchers.any(SupportProgramRequestDTO.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/support")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {"title":"Apoio local", "institution":"Instituição",
                                 "type":"FREE_PROGRAM", "category":"LEGAL", "description":"Descrição",
                                 "coverageType":"MUNICIPAL", "city":"Canoas",
                                 "eligibilityCriteria":"Critérios", "accessInstructions":"Como acessar",
                                 "website":"https://example.org"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.type").value("FREE_PROGRAM"));
    }
}
