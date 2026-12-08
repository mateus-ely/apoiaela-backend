package br.com.apoiaela.offers;

import br.com.apoiaela.accounts.Account;
import br.com.apoiaela.accounts.AccountRepository;
import br.com.apoiaela.accounts.enums.AccountType;
import br.com.apoiaela.offers.enums.Modality;
import br.com.apoiaela.offers.enums.OfferStatus;
import br.com.apoiaela.offers.enums.OfferType;
import br.com.apoiaela.shared.enums.Category;
import br.com.apoiaela.shared.enums.ContactType;
import br.com.apoiaela.support.SupportProgram;
import br.com.apoiaela.support.SupportProgramRepository;
import br.com.apoiaela.support.enums.CoverageType;
import br.com.apoiaela.support.enums.SupportType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@SpringBootTest(properties = "CORS_ALLOWED_ORIGINS=http://localhost:5173")
@AutoConfigureMockMvc
class PublicOfferCatalogIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private OfferRepository offerRepository;

    @Autowired
    private OfferVersionRepository versionRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private SupportProgramRepository supportRepository;

    @BeforeEach
    void setUp() {
        clearOffers();
        supportRepository.deleteAll();

        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Apoio legal", Category.LEGAL, "Canoas", true, false,
                true, OfferStatus.APPROVED);
        saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga de emprego", Category.EMPLOYMENT, "Porto Alegre", true,
                false, true, OfferStatus.APPROVED);
        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Serviço pendente", Category.LEGAL, "Canoas", true, false,
                false, OfferStatus.PENDING);
        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Serviço inativo", Category.LEGAL, "Canoas", false, false,
                true, OfferStatus.APPROVED);
        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Serviço oculto", Category.LEGAL, "Canoas", true, true,
                true, OfferStatus.APPROVED);
        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Versão aprovada não publicada", Category.LEGAL, "Canoas",
                true, false, false, OfferStatus.APPROVED);
        supportRepository.save(supportProgram());
    }

    @AfterEach
    void tearDown() {
        clearOffers();
        supportRepository.deleteAll();
    }

    @Test
    void consultaSemFiltrosRetornaServicosEVagasPublicadasAtivasSemMisturarApoios()
            throws Exception {
        mockMvc.perform(get("/api/offers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].offerType").value("SERVICE"))
                .andExpect(jsonPath("$[0].title").value("Apoio legal"))
                .andExpect(jsonPath("$[1].offerType").value("JOB"))
                .andExpect(jsonPath("$[1].title").value("Vaga de emprego"));
    }

    @Test
    void detalhesPublicosRetornamServicosEVagasSemExporDadosInternos()
            throws Exception {
        Offer service = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Detalhe publico de servico", Category.LEGAL, "Canoas",
                true, false, true, OfferStatus.APPROVED);
        Offer job = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Detalhe publico de vaga", Category.EMPLOYMENT, "Porto Alegre",
                true, false, true, OfferStatus.APPROVED);

        mockMvc.perform(get("/api/offers/{id}", service.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offerType").value("SERVICE"))
                .andExpect(jsonPath("$.title").value("Detalhe publico de servico"))
                .andExpect(jsonPath("$.description").value("Catalog integration test entry"))
                .andExpect(jsonPath("$.contactValue").value("+5551999999999"))
                .andExpect(jsonPath("$.account").doesNotExist())
                .andExpect(jsonPath("$.versions").doesNotExist())
                .andExpect(jsonPath("$.active").doesNotExist())
                .andExpect(jsonPath("$.hideDuringReview").doesNotExist())
                .andExpect(jsonPath("$.status").doesNotExist());

        mockMvc.perform(get("/api/offers/{id}", job.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offerType").value("JOB"))
                .andExpect(jsonPath("$.title").value("Detalhe publico de vaga"))
                .andExpect(jsonPath("$.requirements").doesNotExist())
                .andExpect(jsonPath("$.account").doesNotExist())
                .andExpect(jsonPath("$.versions").doesNotExist())
                .andExpect(jsonPath("$.active").doesNotExist())
                .andExpect(jsonPath("$.hideDuringReview").doesNotExist())
                .andExpect(jsonPath("$.status").doesNotExist());
    }

    @Test
    void detalheDeServicoEPublicoEExclusivoDeServicosPublicados()
            throws Exception {
        Offer service = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico para detalhe", Category.LEGAL, "Canoas",
                true, false, true, OfferStatus.APPROVED);
        Offer job = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga fora do detalhe de servico", Category.EMPLOYMENT, "Canoas",
                true, false, true, OfferStatus.APPROVED);
        Offer inactive = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico inativo para detalhe", Category.LEGAL, "Canoas",
                false, false, true, OfferStatus.APPROVED);
        Offer hidden = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico oculto para detalhe", Category.LEGAL, "Canoas",
                true, true, true, OfferStatus.APPROVED);
        Offer unpublished = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico nao publicado para detalhe", Category.LEGAL, "Canoas",
                true, false, false, OfferStatus.APPROVED);
        Offer pending = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico pendente para detalhe", Category.LEGAL, "Canoas",
                true, false, true, OfferStatus.PENDING);

        SupportProgram supportWithoutMatchingOffer = supportWithoutOfferMatch();

        mockMvc.perform(get("/api/offers/services/{id}", service.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(service.getId()))
                .andExpect(jsonPath("$.offerType").value("SERVICE"))
                .andExpect(jsonPath("$.category").value("LEGAL"))
                .andExpect(jsonPath("$.title").value("Servico para detalhe"))
                .andExpect(jsonPath("$.description").value("Catalog integration test entry"))
                .andExpect(jsonPath("$.providerName").value("Servico para detalhe provider"))
                .andExpect(jsonPath("$.city").value("Canoas"))
                .andExpect(jsonPath("$.state").value("RS"))
                .andExpect(jsonPath("$.modality").value("IN_PERSON"))
                .andExpect(jsonPath("$.contactType").value("WHATSAPP"))
                .andExpect(jsonPath("$.contactValue").value("+5551999999999"))
                .andExpect(jsonPath("$.account").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.active").doesNotExist())
                .andExpect(jsonPath("$.status").doesNotExist())
                .andExpect(jsonPath("$.publishedVersion").doesNotExist())
                .andExpect(jsonPath("$.versions").doesNotExist());

        for (Offer unavailable : List.of(job, inactive, hidden, unpublished, pending)) {
            mockMvc.perform(get("/api/offers/services/{id}", unavailable.getId()))
                    .andExpect(status().isNotFound());
        }
        mockMvc.perform(get("/api/offers/services/{id}", supportWithoutMatchingOffer.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/offers/services/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void detalheDeServicoRejeitaIdentificadoresInvalidos() throws Exception {
        mockMvc.perform(get("/api/offers/services/{id}", 0))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/offers/services/{id}", "not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void detalheDeVagaEPublicoEExclusivoDeVagasPublicadas()
            throws Exception {
        Offer job = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga para detalhe", Category.EMPLOYMENT, "Porto Alegre",
                true, false, true, OfferStatus.APPROVED);
        OfferVersion jobVersion = versionRepository.findById(job.getPublishedVersion().getId())
                .orElseThrow();
        jobVersion.setRequirements("Two years of experience");
        versionRepository.save(jobVersion);

        Offer service = saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico fora do detalhe da vaga", Category.EMPLOYMENT, "Porto Alegre",
                true, false, true, OfferStatus.APPROVED);
        Offer inactive = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga inativa para detalhe", Category.EMPLOYMENT, "Canoas",
                false, false, true, OfferStatus.APPROVED);
        Offer hidden = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga oculta para detalhe", Category.EMPLOYMENT, "Canoas",
                true, true, true, OfferStatus.APPROVED);
        Offer unpublished = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga nao publicada para detalhe", Category.EMPLOYMENT, "Canoas",
                true, false, false, OfferStatus.APPROVED);
        Offer pending = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga pendente para detalhe", Category.EMPLOYMENT, "Canoas",
                true, false, true, OfferStatus.PENDING);

        SupportProgram supportWithoutMatchingOffer = supportWithoutOfferMatch();

        mockMvc.perform(get("/api/offers/jobs/{id}", job.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(job.getId()))
                .andExpect(jsonPath("$.offerType").value("JOB"))
                .andExpect(jsonPath("$.category").value("EMPLOYMENT"))
                .andExpect(jsonPath("$.title").value("Vaga para detalhe"))
                .andExpect(jsonPath("$.description").value("Catalog integration test entry"))
                .andExpect(jsonPath("$.providerName").value("Vaga para detalhe provider"))
                .andExpect(jsonPath("$.city").value("Porto Alegre"))
                .andExpect(jsonPath("$.state").value("RS"))
                .andExpect(jsonPath("$.modality").value("IN_PERSON"))
                .andExpect(jsonPath("$.requirements").value("Two years of experience"))
                .andExpect(jsonPath("$.contactType").value("EMAIL"))
                .andExpect(jsonPath("$.contactValue").value("jobs@example.test"))
                .andExpect(jsonPath("$.account").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.active").doesNotExist())
                .andExpect(jsonPath("$.status").doesNotExist())
                .andExpect(jsonPath("$.publishedVersion").doesNotExist())
                .andExpect(jsonPath("$.versions").doesNotExist());

        for (Offer unavailable : List.of(service, inactive, hidden, unpublished, pending)) {
            mockMvc.perform(get("/api/offers/jobs/{id}", unavailable.getId()))
                    .andExpect(status().isNotFound());
        }
        mockMvc.perform(get("/api/offers/jobs/{id}", supportWithoutMatchingOffer.getId()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/offers/jobs/{id}", Long.MAX_VALUE))
                .andExpect(status().isNotFound());
    }

    @Test
    void detalheDeVagaRejeitaIdentificadoresInvalidos() throws Exception {
        mockMvc.perform(get("/api/offers/jobs/{id}", 0))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/offers/jobs/{id}", "not-a-number"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void detalhesPublicosNaoRetornamOfertasInativasOcultasPendentesOuNaoPublicadas()
            throws Exception {
        Offer inactive = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Detalhe de vaga inativa", Category.EMPLOYMENT, "Canoas",
                false, false, true, OfferStatus.APPROVED);
        Offer hidden = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Detalhe de vaga oculta", Category.EMPLOYMENT, "Canoas",
                true, true, true, OfferStatus.APPROVED);
        Offer pending = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Detalhe de vaga pendente", Category.EMPLOYMENT, "Canoas",
                true, false, true, OfferStatus.PENDING);
        Offer unpublished = saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Detalhe de vaga nao publicada", Category.EMPLOYMENT, "Canoas",
                true, false, false, OfferStatus.APPROVED);

        for (Offer offer : List.of(inactive, hidden, pending, unpublished)) {
            mockMvc.perform(get("/api/offers/{id}", offer.getId()))
                    .andExpect(status().isNotFound());
        }
    }

    @Test
    void filtrosDeTipoCategoriaECidadeRetornamSomenteOfertasCorrespondentes()
            throws Exception {
        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Apoio legal em outra cidade", Category.LEGAL, "Porto Alegre",
                true, false, true, OfferStatus.APPROVED);
        saveOffer(AccountType.NGO, OfferType.SERVICE,
                "Apoio de saúde em Canoas", Category.HEALTH, "Canoas",
                true, false, true, OfferStatus.APPROVED);

        mockMvc.perform(get("/api/offers")
                        .param("type", "SERVICE")
                        .param("category", "LEGAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/offers")
                        .param("type", "SERVICE")
                        .param("city", "Canoas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/offers")
                        .param("type", "SERVICE")
                        .param("category", "LEGAL")
                        .param("city", "canoas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].offerType").value("SERVICE"))
                .andExpect(jsonPath("$[0].title").value("Apoio legal"));

        mockMvc.perform(get("/api/offers").param("type", "JOB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].offerType").value("JOB"));
    }

    @Test
    void filtrosDeVagasPorCategoriaECidadeSaoCombinadosESomenteRetornamVagasAtivasPublicadas()
            throws Exception {
        saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga de emprego em Canoas", Category.EMPLOYMENT, "Canoas",
                true, false, true, OfferStatus.APPROVED);
        saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga inativa", Category.EMPLOYMENT, "Canoas",
                false, false, true, OfferStatus.APPROVED);
        saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga oculta", Category.EMPLOYMENT, "Canoas",
                true, true, true, OfferStatus.APPROVED);
        saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga nao publicada", Category.EMPLOYMENT, "Canoas",
                true, false, false, OfferStatus.APPROVED);
        saveOffer(AccountType.COMPANY, OfferType.JOB,
                "Vaga pendente", Category.EMPLOYMENT, "Canoas",
                true, false, true, OfferStatus.PENDING);
        saveOffer(AccountType.PROFESSIONAL, OfferType.SERVICE,
                "Servico na categoria de vagas", Category.EMPLOYMENT,
                "Porto Alegre", true, false, true, OfferStatus.APPROVED);

        mockMvc.perform(get("/api/offers")
                        .param("type", "JOB")
                        .param("category", "EMPLOYMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/offers")
                        .param("type", "JOB")
                        .param("city", "Porto Alegre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].offerType").value("JOB"))
                .andExpect(jsonPath("$[0].title").value("Vaga de emprego"));

        mockMvc.perform(get("/api/offers")
                        .param("type", "JOB")
                        .param("category", "EMPLOYMENT")
                        .param("city", "Porto Alegre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].offerType").value("JOB"))
                .andExpect(jsonPath("$[0].title").value("Vaga de emprego"));

        mockMvc.perform(get("/api/offers")
                        .param("type", "JOB")
                        .param("city", "Pelotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/offers")
                        .param("type", "JOB")
                        .param("category", "LEGAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void consultaSemCorrespondenciasRetornaListaVazia() throws Exception {
        mockMvc.perform(get("/api/offers")
                        .param("city", "Pelotas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void parametrosDeTipoOuCategoriaInvalidosRetornamBadRequest() throws Exception {
        mockMvc.perform(get("/api/offers").param("type", "SUPPORT"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/offers").param("category", "NOT_A_CATEGORY"))
                .andExpect(status().isBadRequest());
    }

    private Offer saveOffer(
            AccountType accountType,
            OfferType offerType,
            String title,
            Category category,
            String city,
            boolean active,
            boolean hidden,
            boolean published,
            OfferStatus versionStatus
    ) {
        Account account = new Account();
        account.setName(title + " provider");
        account.setEmail(title.toLowerCase().replace(' ', '-') + "@example.test");
        account.setPasswordHash("not-used-by-this-test");
        account.setAccountType(accountType);
        account.setActive(true);
        account = accountRepository.save(account);

        Offer offer = new Offer();
        offer.setAccount(account);
        offer.setOfferType(offerType);
        offer.setActive(active);
        offer.setHideDuringReview(hidden);
        offer = offerRepository.save(offer);

        OfferVersion version = new OfferVersion();
        version.setOffer(offer);
        version.setCategory(category);
        version.setTitle(title);
        version.setDescription("Catalog integration test entry");
        version.setCity(city);
        version.setState("RS");
        version.setModality(Modality.IN_PERSON);
        version.setContactType(offerType == OfferType.JOB
                ? ContactType.EMAIL : ContactType.WHATSAPP);
        version.setContactValue(offerType == OfferType.JOB
                ? "jobs@example.test" : "+5551999999999");
        version.setStatus(versionStatus);
        version.setVersionNumber(1);
        version.setSubmittedAt(java.time.LocalDateTime.now());
        version = versionRepository.save(version);

        if (published) {
            offer.setPublishedVersion(version);
            return offerRepository.save(offer);
        }
        return offer;
    }

    private SupportProgram supportProgram() {
        return supportProgram("Canal SUPPORT");
    }

    private SupportProgram supportWithoutOfferMatch() {
        int suffix = 0;
        SupportProgram support;
        do {
            support = supportRepository.save(supportProgram(
                    "Canal SUPPORT separado " + suffix++));
        } while (offerRepository.existsById(support.getId()));
        return support;
    }

    private SupportProgram supportProgram(String title) {
        SupportProgram support = new SupportProgram();
        support.setTitle(title);
        support.setInstitution("Public institution");
        support.setType(SupportType.OFFICIAL_CHANNEL);
        support.setCategory(Category.LEGAL);
        support.setDescription("Support channel outside the offers catalog");
        support.setCoverageType(CoverageType.NATIONAL);
        support.setEligibilityCriteria("Open to everyone");
        support.setAccessInstructions("Contact the institution");
        support.setActive(true);
        return support;
    }

    private void clearOffers() {
        var offers = offerRepository.findAll();
        offers.forEach(offer -> offer.setPublishedVersion(null));
        offerRepository.saveAll(offers);
        versionRepository.deleteAll();
        offerRepository.deleteAll();
        accountRepository.deleteAll();
    }
}
