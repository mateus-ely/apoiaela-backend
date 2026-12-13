package br.com.apoiaela.config;

import br.com.apoiaela.support.SupportProgramController;
import br.com.apoiaela.support.SupportProgramService;
import br.com.apoiaela.accounts.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(SupportProgramController.class)
@Import({SecurityConfig.class, CorsConfig.class})
@TestPropertySource(properties =
        "CORS_ALLOWED_ORIGINS=https://frontend.example.test,https://admin.example.test")
class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SupportProgramService service;

    @MockitoBean
    private AccountService accountService;

    @Test
    void permitePreflightDeOrigemConfiguradaComAuthorization() throws Exception {
        mockMvc.perform(options("/api/support")
                        .header(HttpHeaders.ORIGIN, "https://frontend.example.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        "https://frontend.example.test"))
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
                        org.hamcrest.Matchers.containsString("GET")))
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS,
                        org.hamcrest.Matchers.containsString("Authorization")));
    }

    @Test
    void permiteSegundaOrigemConfigurada() throws Exception {
        mockMvc.perform(options("/api/support")
                        .header(HttpHeaders.ORIGIN, "https://admin.example.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
                        "https://admin.example.test"));
    }

    @Test
    void rejeitaPreflightDeOrigemNaoConfigurada() throws Exception {
        mockMvc.perform(options("/api/support")
                        .header(HttpHeaders.ORIGIN, "https://untrusted.example.test")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void rejeitaOrigemWildcard() {
        assertThrows(IllegalArgumentException.class,
                () -> new CorsConfig("https://frontend.example.test, *"));
    }
}
