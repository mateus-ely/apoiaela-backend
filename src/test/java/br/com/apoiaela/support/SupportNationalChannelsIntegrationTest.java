package br.com.apoiaela.support;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.offers.Offer;
import br.com.apoiaela.offers.OfferRepository;
import br.com.apoiaela.offers.OfferVersion;
import br.com.apoiaela.offers.OfferVersionRepository;
import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = "CORS_ALLOWED_ORIGINS=http://localhost:5173")
@AutoConfigureMockMvc
class SupportNationalChannelsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SupportProgramRepository repository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private OfferVersionRepository offerVersionRepository;

    @BeforeEach
    void setUp() {
        clearOffers();
        repository.deleteAll();
        repository.save(program(
                "Apoio local ativo", SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true
        ));
        repository.save(program(
                "Canal nacional ativo", SupportType.OFFICIAL_CHANNEL,
                CoverageType.NATIONAL, null, true
        ));
        repository.save(program(
                "Apoio de outra cidade", SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Porto Alegre", true
        ));
        repository.save(program(
                "Apoio local inativo", SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", false
        ));
        repository.save(program(
                "Programa nacional", SupportType.FREE_PROGRAM,
                CoverageType.NATIONAL, null, true
        ));
    }

    @AfterEach
    void tearDown() {
        clearOffers();
    }

    @Test
    void consultaPublicaCombinaApoioLocalAtivoComCanalNacional() throws Exception {
        createPublishedServiceOffer();

        mockMvc.perform(get("/api/support")
                        .param("category", "LEGAL")
                        .param("city", "Canoas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Apoio local ativo"))
                .andExpect(jsonPath("$[0].type").value("FREE_PROGRAM"))
                .andExpect(jsonPath("$[1].title").value("Canal nacional ativo"))
                .andExpect(jsonPath("$[1].type").value("OFFICIAL_CHANNEL"))
                .andExpect(jsonPath("$[1].coverageType").value("NATIONAL"));
    }

    @Test
    void incluiCanalNacionalMesmoQuandoCidadeNaoTemApoioLocal() throws Exception {
        mockMvc.perform(get("/api/support")
                        .param("category", "LEGAL")
                        .param("city", "Pelotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Canal nacional ativo"));
    }

    @Test
    void retornaListaVaziaQuandoNaoHaApoioOuCanalNacionalCorrespondente()
            throws Exception {
        mockMvc.perform(get("/api/support")
                        .param("category", "PSYCHOLOGICAL")
                        .param("city", "Pelotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void detalhesPublicosRetornamContatosCadastradosSemInventarCamposAusentes()
            throws Exception {
        SupportProgram withContacts = program(
                "Apoio com contatos", SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true
        );
        withContacts.setPhone("0800123456");
        withContacts.setWhatsapp("51999999999");
        withContacts.setEmail("contato@example.test");
        withContacts.setWebsite("https://example.test/apoio");
        withContacts = repository.saveAndFlush(withContacts);

        mockMvc.perform(get("/api/support/{id}", withContacts.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").value("0800123456"))
                .andExpect(jsonPath("$.whatsapp").value("51999999999"))
                .andExpect(jsonPath("$.email").value("contato@example.test"))
                .andExpect(jsonPath("$.website").value("https://example.test/apoio"))
                .andExpect(jsonPath("$.active").doesNotExist())
                .andExpect(jsonPath("$.createdAt").doesNotExist())
                .andExpect(jsonPath("$.updatedAt").doesNotExist());

        SupportProgram withoutContacts = repository.saveAndFlush(program(
                "Apoio sem contatos", SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", true
        ));

        mockMvc.perform(get("/api/support/{id}", withoutContacts.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phone").doesNotExist())
                .andExpect(jsonPath("$.whatsapp").doesNotExist())
                .andExpect(jsonPath("$.email").doesNotExist())
                .andExpect(jsonPath("$.website").doesNotExist());

        SupportProgram inactive = program(
                "Apoio inativo com contato", SupportType.FREE_PROGRAM,
                CoverageType.MUNICIPAL, "Canoas", false
        );
        inactive.setEmail("restrito@example.test");
        inactive = repository.saveAndFlush(inactive);

        mockMvc.perform(get("/api/support/{id}", inactive.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejeitaCategoriaInvalida() throws Exception {
        mockMvc.perform(get("/api/support")
                        .param("category", "NOT_A_SUPPORT_CATEGORY"))
                .andExpect(status().isBadRequest());
    }

    private SupportProgram program(
            String title,
            SupportType type,
            CoverageType coverageType,
            String city,
            boolean active
    ) {
        var program = new SupportProgram();
        program.setTitle(title);
        program.setInstitution("Instituição de teste");
        program.setType(type);
        program.setCategory(Category.LEGAL);
        program.setDescription("Descrição de teste");
        program.setCoverageType(coverageType);
        program.setCity(city);
        program.setEligibilityCriteria("Critérios de teste");
        program.setAccessInstructions("Instruções de teste");
        program.setActive(active);
        return program;
    }

    private void createPublishedServiceOffer() {
        var account = new Account();
        account.setName("Service provider");
        account.setEmail("service-provider@example.test");
        account.setPasswordHash("not-used-by-this-test");
        account.setAccountType(AccountType.PROFESSIONAL);
        account.setActive(true);
        account = accountRepository.save(account);

        var offer = new Offer();
        offer.setAccount(account);
        offer.setOfferType(OfferType.SERVICE);
        offer.setActive(true);
        offer.setHideDuringReview(false);
        offer = offerRepository.save(offer);

        var version = new OfferVersion();
        version.setOffer(offer);
        version.setCategory(Category.LEGAL);
        version.setTitle("Service offer in same city");
        version.setDescription("Published service for separation test");
        version.setCity("Canoas");
        version.setState("RS");
        version.setModality(Modality.ONLINE);
        version.setContactType(ContactType.WEBSITE);
        version.setContactValue("https://service.example.test");
        version.setStatus(OfferStatus.APPROVED);
        version.setVersionNumber(1);
        version.setSubmittedAt(java.time.LocalDateTime.now());
        version = offerVersionRepository.save(version);

        offer.setPublishedVersion(version);
        offerRepository.save(offer);
    }

    private void clearOffers() {
        var offers = offerRepository.findAll();
        offers.forEach(offer -> offer.setPublishedVersion(null));
        offerRepository.saveAll(offers);
        offerVersionRepository.deleteAll();
        offerRepository.deleteAll();
        accountRepository.deleteAll();
    }
}
