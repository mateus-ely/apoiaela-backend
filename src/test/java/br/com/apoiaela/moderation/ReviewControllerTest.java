package br.com.apoiaela.moderation;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountPrincipal;
import br.com.apoiaela.accounts.AccountService;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.config.SecurityConfig;
import br.com.apoiaela.moderation.dto.PendingReviewDTO;
import br.com.apoiaela.moderation.dto.ReviewDecisionRequest;
import br.com.apoiaela.moderation.dto.ReviewResultDTO;
import br.com.apoiaela.moderation.enums.ReviewDecision;
import br.com.apoiaela.offers.dto.OfferResponseDTO;
import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReviewController.class)
@Import(SecurityConfig.class)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReviewService service;

    @MockitoBean
    private AccountService accountService;

    @Test
    void reviewQueueIsRestrictedToAdmins() throws Exception {
        mockMvc.perform(get("/api/admin/reviews/pending"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/reviews/pending")
                        .with(user("provider").roles("PROFESSIONAL")))
                .andExpect(status().isForbidden());

        when(service.findPending()).thenReturn(List.of(new PendingReviewDTO(
                12L, 8L, 1, LocalDateTime.parse("2026-12-01T10:00:00"),
                new OfferResponseDTO(8L, OfferType.SERVICE, Category.LEGAL, "Legal support",
                        "Description", "Provider", "Canoas", "RS", Modality.IN_PERSON,
                        null, null, null, ContactType.WHATSAPP, "+5551999999999")
        )));
        mockMvc.perform(get("/api/admin/reviews/pending")
                        .with(user(new AccountPrincipal(admin()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].versionId").value(12))
                .andExpect(jsonPath("$[0].offer.title").value("Legal support"));
    }

    @Test
    void adminCanSubmitValidDecision() throws Exception {
        when(service.decide(org.mockito.ArgumentMatchers.eq(12L),
                org.mockito.ArgumentMatchers.any(ReviewDecisionRequest.class), org.mockito.ArgumentMatchers.eq(3L)))
                .thenReturn(new ReviewResultDTO(21L, 8L, 12L, ReviewDecision.CHANGES_REQUESTED,
                        OfferStatus.CHANGES_REQUESTED, "Add service conditions"));

        mockMvc.perform(post("/api/admin/reviews/12")
                        .with(user(new AccountPrincipal(admin())))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"decision\":\"CHANGES_REQUESTED\",\"feedback\":\"Add service conditions\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CHANGES_REQUESTED"))
                .andExpect(jsonPath("$.feedback").value("Add service conditions"));
    }

    private Account admin() {
        Account account = new Account();
        account.setId(3L);
        account.setName("Admin");
        account.setEmail("admin@example.org");
        account.setPasswordHash("hash");
        account.setAccountType(AccountType.ADMIN);
        account.setActive(true);
        return account;
    }
}
