package br.com.apoiaela.accounts;

import br.com.apoiaela.accounts.dto.AccountRegistrationRequest;
import br.com.apoiaela.accounts.dto.AccountResponseDTO;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AccountController.class)
@Import(SecurityConfig.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService service;

    @Test
    void registrationAcceptsOnlyValidatedPublicAccountDataAndReturnsSafeDto() throws Exception {
        when(service.register(any(AccountRegistrationRequest.class))).thenReturn(
                new AccountResponseDTO(7L, "Ana", null, "ana@example.org", AccountType.PROFESSIONAL)
        );

        mockMvc.perform(post("/api/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ana","email":"ana@example.org","password":"secret",
                                 "accountType":"PROFESSIONAL"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.email").value("ana@example.org"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());
    }

    @Test
    void invalidRegistrationPayloadReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/accounts")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"", "email":"not-an-email", "password":"",
                                 "accountType":"PROFESSIONAL"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void accountProfileRequiresAuthenticationAndUsesTheAuthenticatedId() throws Exception {
        mockMvc.perform(get("/api/accounts/me"))
                .andExpect(status().isUnauthorized());

        Account account = new Account();
        account.setId(7L);
        account.setName("Ana");
        account.setEmail("ana@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(AccountType.PROFESSIONAL);
        account.setActive(true);
        when(service.getById(7L)).thenReturn(
                new AccountResponseDTO(7L, "Ana", null, "ana@example.org", AccountType.PROFESSIONAL)
        );

        mockMvc.perform(get("/api/accounts/me").with(user(new AccountPrincipal(account))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7));
    }
}
