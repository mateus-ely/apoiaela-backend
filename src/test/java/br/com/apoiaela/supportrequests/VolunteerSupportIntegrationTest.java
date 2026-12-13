package br.com.apoiaela.supportrequests;

import br.com.apoiaela.accounts.AccountService;
import br.com.apoiaela.accounts.dto.AccountRegistrationRequest;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.volunteers.VolunteerService;
import br.com.apoiaela.volunteers.dto.VolunteerDecision;
import br.com.apoiaela.volunteers.dto.VolunteerRegistration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class VolunteerSupportIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired AccountService accounts;
    @Autowired VolunteerService volunteers;
    @Autowired SupportRequestService requests;

    @Test
    void onlyAnApprovedVolunteerInTheCorrectQueueCanAcceptAndOnlyTheApplicantSeesTheName() throws Exception {
        var applicant = accounts.register(new AccountRegistrationRequest(
                "Solicitante", null, "requester@example.test", "Test1234", AccountType.APPLICANT));
        var stranger = accounts.register(new AccountRegistrationRequest(
                "Outra solicitante", null, "other@example.test", "Test1234", AccountType.APPLICANT));
        accounts.provisionAdmin("Admin", "workflow-admin@example.test", "Test1234");
        var admin = accounts.loadUserByUsername("workflow-admin@example.test");
        var legal = register("Jurídico", "legal@example.test", SupportArea.LEGAL);
        var psychology = register("Psicologia", "psy@example.test", SupportArea.PSYCHOLOGICAL);
        var rejected = register("Rejeitado", "rejected@example.test", SupportArea.LEGAL);

        mvc.perform(get("/api/support-requests/queue").with(user(legal))).andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/volunteers/{id}/decision", legal.getId())
                        .with(user(legal)).with(csrf()).contentType("application/json")
                        .content("{\"decision\":\"APPROVED\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/admin/volunteers/{id}/decision", legal.getId())
                        .with(user(admin)).with(csrf()).contentType("application/json")
                        .content("{\"decision\":\"APPROVED\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("APPROVED"));
        volunteers.decide(psychology.getId(), admin.getId(), new VolunteerDecision(VolunteerDecision.Decision.APPROVED));
        volunteers.decide(rejected.getId(), admin.getId(), new VolunteerDecision(VolunteerDecision.Decision.REJECTED));
        mvc.perform(get("/api/support-requests/queue").with(user(rejected))).andExpect(status().isForbidden());

        var owner = accounts.loadUserByUsername(applicant.email());
        mvc.perform(post("/api/support-requests").with(user(owner)).with(csrf()).contentType("application/json")
                        .content("{\"area\":\"LEGAL\",\"city\":\"Canoas\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("WAITING"))
                .andExpect(jsonPath("$.volunteerName").doesNotExist());
        var id = requests.mine(applicant.id()).getFirst().id();

        mvc.perform(get("/api/support-requests/queue").with(user(legal)))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(id))
                .andExpect(jsonPath("$[0].applicantId").doesNotExist());
        mvc.perform(get("/api/support-requests/queue").with(user(psychology)))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(post("/api/support-requests/queue/{id}/accept", id).with(user(psychology)).with(csrf()))
                .andExpect(status().isNotFound());
        mvc.perform(post("/api/support-requests/queue/{id}/accept", id).with(user(legal)).with(csrf()))
                .andExpect(status().isNoContent());
        mvc.perform(post("/api/support-requests/queue/{id}/accept", id).with(user(legal)).with(csrf()))
                .andExpect(status().isConflict());
        mvc.perform(get("/api/support-requests/{id}", id).with(user(owner)))
                .andExpect(status().isOk()).andExpect(jsonPath("$.volunteerName").value("Jurídico"));
        mvc.perform(get("/api/support-requests/{id}", id).with(user(accounts.loadUserByUsername(stranger.email()))))
                .andExpect(status().isNotFound());
    }

    private br.com.apoiaela.accounts.AccountPrincipal register(String name, String email, SupportArea area) {
        volunteers.register(new VolunteerRegistration(name, email, "Test1234", area, "TEST-RN"));
        return accounts.loadUserByUsername(email);
    }
}
