package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.enums.AccountType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private AccountRepository accountRepository;
    @Autowired
    private org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearAccounts() {
        accountRepository.deleteAll();
    }

    @Test
    void csrfEndpointStoresTokenInBrowserSession() throws Exception {
        var result = mockMvc.perform(get("/api/auth/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.headerName").value("X-CSRF-TOKEN"))
                .andReturn();

        org.junit.jupiter.api.Assertions.assertNotNull(result.getRequest().getSession(false));
    }

    @Test
    void frontendCanReadUnauthorizedSessionResponse() throws Exception {
        mockMvc.perform(get("/api/accounts/me")
                        .with(request -> {
                            request.setServerPort(8080);
                            return request;
                        })
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
    }

    @Test
    void loginCreatesSessionAndLogoutInvalidatesIt() throws Exception {
        Account account = new Account();
        account.setName("Ana");
        account.setEmail("ana@example.org");
        account.setPasswordHash(passwordEncoder.encode("secret-password"));
        account.setAccountType(AccountType.PROFESSIONAL);
        account.setActive(true);
        accountRepository.saveAndFlush(account);

        var login = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ANA@example.org\",\"password\":\"secret-password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.org"))
                .andExpect(jsonPath("$.accountType").value("PROFESSIONAL"))
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        org.junit.jupiter.api.Assertions.assertNotNull(session);

        mockMvc.perform(get("/api/accounts/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(account.getId()));

        mockMvc.perform(post("/api/auth/logout").session(session).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/accounts/me").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRejectsIncorrectCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"missing@example.org\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void publicRegistrationAcceptsOnlyNonAdminAccountTypes() throws Exception {
        for (AccountType accountType : new AccountType[]{
                AccountType.PROFESSIONAL, AccountType.NGO, AccountType.COMPANY
        }) {
            mockMvc.perform(post("/api/accounts")
                            .with(csrf())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"name":"Public user","email":"%s@example.org",
                                     "password":"secret-password","accountType":"%s"}
                                    """.formatted(accountType.name().toLowerCase(), accountType.name())))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.accountType").value(accountType.name()));
        }

        mockMvc.perform(post("/api/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Attempted admin","email":"admin@example.org",
                                 "password":"secret-password","accountType":"ADMIN"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void accountTypeRestrictsAdministrativeEndpointsAndAccountProfileCannotBeChanged() throws Exception {
        mockMvc.perform(get("/api/admin/reviews/pending"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/reviews/pending")
                        .with(user("professional").roles("PROFESSIONAL")))
                .andExpect(status().isForbidden());

        Account admin = new Account();
        admin.setName("Administrator");
        admin.setEmail("admin@example.org");
        admin.setPasswordHash(passwordEncoder.encode("secret-password"));
        admin.setAccountType(AccountType.ADMIN);
        admin.setActive(true);
        accountRepository.saveAndFlush(admin);

        var login = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"admin@example.org\",\"password\":\"secret-password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountType").value("ADMIN"))
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) login.getRequest().getSession(false);

        mockMvc.perform(get("/api/admin/reviews/pending").session(adminSession))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/accounts/me")
                        .with(user("professional").roles("PROFESSIONAL"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"accountType\":\"ADMIN\"}"))
                .andExpect(status().isMethodNotAllowed());
    }
}
