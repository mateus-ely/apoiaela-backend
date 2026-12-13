package br.com.apoiaela.offers;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.accounts.AccountService;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.config.SecurityConfig;
import br.com.apoiaela.offers.dto.OfferSubmissionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OfferController.class)
@Import(SecurityConfig.class)
class OfferControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OfferService service;

    @MockitoBean
    private AccountService accountService;

    @Test
    void publicCatalogIsAccessibleWithoutLoginAndEmptyResultsAreAnEmptyArray() throws Exception {
        when(service.findPublicOffers(null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/offers"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        verify(service).findPublicOffers(null, null, null);
    }

    @Test
    void ownerRoutesRequireAnOffererAccount() throws Exception {
        mockMvc.perform(get("/api/offers/mine"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/offers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void administratorCannotUseOffererSubmissionRoute() throws Exception {
        mockMvc.perform(post("/api/offers")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void serviceSubmissionIsUnavailable() throws Exception {
        Account account = account();
        when(service.submit(any(OfferSubmissionRequest.class), any(AccountPrincipal.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Service publication is unavailable"));

        mockMvc.perform(post("/api/offers")
                        .with(user(new AccountPrincipal(account)))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"offerType":"SERVICE", "category":"LEGAL",
                                 "title":"Legal support", "description":"Free support",
                                 "city":"Canoas", "state":"RS", "modality":"IN_PERSON",
                                 "contactType":"WHATSAPP", "contactValue":"+5551999999999"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidSubmissionIsRejectedAtTheControllerBoundary() throws Exception {
        mockMvc.perform(post("/api/offers")
                        .with(user(new AccountPrincipal(account())))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"offerType\":\"SERVICE\",\"category\":\"LEGAL\"}"))
                .andExpect(status().isBadRequest());
    }

    private Account account() {
        Account account = new Account();
        account.setId(7L);
        account.setName("Provider");
        account.setEmail("provider@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(AccountType.PROFESSIONAL);
        account.setActive(true);
        return account;
    }
}
